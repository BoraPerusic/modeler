package org.tatrman.ttr.parser.loader

import org.antlr.v4.runtime.BaseErrorListener
import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.RecognitionException
import org.antlr.v4.runtime.Recognizer
import org.tatrman.ttr.parser.generated.TTRLexer
import org.tatrman.ttr.parser.generated.TTRParser
import org.tatrman.ttr.parser.model.Definition
import org.tatrman.ttr.parser.model.ImportStatement
import org.tatrman.ttr.parser.model.SchemaDirective
import org.tatrman.ttr.parser.walker.TtrWalker
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Public TTR parser entry point. Boots ANTLR, walks the parse tree, and
 * surfaces a [ParseResult] with typed [Definition]s plus structured errors.
 *
 * Three call shapes:
 *   - [parseString]    in-memory content, optional file label for diagnostics
 *   - [parseFile]      single `.ttr` file
 *   - [parseDirectory] every `.ttr` file under a root, recursive by default
 *
 * Syntax errors never throw; they accumulate on `ParseResult.errors`. On any
 * parser error, `ParseResult.definitions` is empty — no partial trees.
 */
object TtrLoader {
    fun parseString(
        content: String,
        fileLabel: String = "<inline>",
    ): ParseResult {
        val errors = mutableListOf<ParseError>()
        val lines = content.lines()
        val errorListener =
            object : BaseErrorListener() {
                override fun syntaxError(
                    recognizer: Recognizer<*, *>?,
                    offendingSymbol: Any?,
                    line: Int,
                    charPositionInLine: Int,
                    msg: String?,
                    e: RecognitionException?,
                ) {
                    val lineContent = lines.getOrNull(line - 1)?.take(200) ?: "<unknown>"
                    errors +=
                        ParseError(
                            file = fileLabel,
                            line = line,
                            column = charPositionInLine + 1,
                            message = "$msg\n        at: $lineContent",
                        )
                }
            }
        val lexer = TTRLexer(CharStreams.fromString(content))
        lexer.removeErrorListeners()
        lexer.addErrorListener(errorListener)
        val parser = TTRParser(CommonTokenStream(lexer))
        parser.removeErrorListeners()
        parser.addErrorListener(errorListener)

        val doc = parser.document()
        if (errors.isNotEmpty()) {
            return ParseResult(
                definitions = emptyList(),
                schemaDirective = null,
                errors = errors,
                sourceFile = fileLabel,
            )
        }
        val walked = TtrWalker(fileLabel).visitDocument(doc)
        return if (walked.errors.isNotEmpty()) {
            ParseResult(
                definitions = emptyList(),
                schemaDirective = null,
                errors = walked.errors,
                sourceFile = fileLabel,
            )
        } else {
            ParseResult(
                definitions = walked.definitions,
                schemaDirective = walked.schemaDirective,
                errors = emptyList(),
                warnings = walked.warnings,
                sourceFile = fileLabel,
                packageName = walked.packageName,
                imports = walked.imports,
            )
        }
    }

    fun parseFile(path: Path): ParseResult {
        val content =
            try {
                Files.readString(path)
            } catch (ex: Exception) {
                return ParseResult(
                    definitions = emptyList(),
                    schemaDirective = null,
                    errors =
                        listOf(
                            ParseError(
                                file = path.toString(),
                                line = -1,
                                column = -1,
                                message = "could not read file: ${ex.message}",
                            ),
                        ),
                    sourceFile = path.toString(),
                )
            }
        return parseString(content, fileLabel = path.toString())
    }

    fun parseDirectory(
        rootPath: Path,
        recursive: Boolean = true,
    ): List<ParseResult> {
        if (!Files.isDirectory(rootPath)) return emptyList()
        val depth = if (recursive) Int.MAX_VALUE else 1
        return Files.walk(rootPath, depth).use { stream ->
            stream
                .filter {
                    Files.isRegularFile(it) &&
                        it.fileName.toString().endsWith(".ttr") &&
                        !it.fileName.toString().endsWith(".ttrg")
                }.sorted()
                .map { parseFile(it) }
                .toList()
        }
    }

    @Suppress("unused")
    fun parseFile(path: String): ParseResult = parseFile(Paths.get(path))
}

/**
 * Result of one parse attempt.
 *
 * On success: `errors` is empty, `definitions` fully populated. On a syntax
 * error: `errors` carries entries and `definitions` is empty (no partial
 * trees). `ok` is gated on errors only; warnings never block ingestion.
 */
data class ParseResult(
    val definitions: List<Definition>,
    val schemaDirective: SchemaDirective?,
    val errors: List<ParseError>,
    val sourceFile: String,
    val warnings: List<ParseWarning> = emptyList(),
    /** The `package <qualifiedName>` declared at the top of the file, if any. */
    val packageName: String? = null,
    /** All `import <qualifiedName> [.*]` statements in file order. */
    val imports: List<ImportStatement> = emptyList(),
) {
    val ok: Boolean get() = errors.isEmpty()
}

data class ParseError(
    val file: String,
    val line: Int,
    val column: Int,
    val message: String,
) {
    override fun toString(): String = "$file:$line:$column: $message"
}

data class ParseWarning(
    val file: String,
    val line: Int,
    val column: Int,
    val message: String,
) {
    override fun toString(): String = "$file:$line:$column: $message"
}
