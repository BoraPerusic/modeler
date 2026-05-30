package org.tatrman.ttr.parser.conformance

import org.tatrman.ttr.parser.loader.ParseResult

/**
 * Emits the normalised conformance JSON (contracts.md §5) so the TS and Kotlin
 * parsers can be diffed structurally.
 *
 * Stage 1.3 ships a stub only — the real implementation (sorted keys, TTR-kind
 * discriminator, surface-name property map, no SourceLocation) lands in stage
 * 1.6 along with `DumpSchemaSpec`. The stub keeps the test module compiling;
 * `DumpSchemaSpec` stays red at runtime until then.
 */
object ConformanceDump {
    fun dump(result: ParseResult): String = TODO("conformance dump — implemented in stage 1.6")
}
