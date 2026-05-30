plugins {
    base
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint)
    `java-library`
    `maven-publish`
    antlr
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}

// The canonical grammar lives in the pnpm workspace; the Kotlin build reads it
// directly — no copy, no sync, no header rewriting (see docs/grammar-master/).
val canonicalGrammar = file("../../grammar/src/TTR.g4")

sourceSets["main"].antlr.setSrcDirs(listOf(canonicalGrammar.parentFile))

val generatedPackage = "org.tatrman.ttr.parser.generated"

tasks.named<org.gradle.api.plugins.antlr.AntlrTask>("generateGrammarSource") {
    source = fileTree(canonicalGrammar.parentFile) { include("TTR.g4") }
    arguments = arguments + listOf("-visitor", "-long-messages", "-package", generatedPackage)
    // The ANTLR plugin emits flat unless the .g4 sits under a matching path; we
    // reject that source-folder convention (docs/grammar-master/architecture.md),
    // so nest the output dir to the -package path to match the documented layout.
    outputDirectory =
        layout.buildDirectory
            .dir("generated-src/antlr/main/${generatedPackage.replace('.', '/')}")
            .get()
            .asFile
}

dependencies {
    antlr(libs.antlr.tool)
    api(libs.antlr.runtime)
    implementation(libs.slf4j.api)

    testImplementation(libs.bundles.kotest)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlin.reflect)
}

tasks.named("compileKotlin") { dependsOn("generateGrammarSource") }
tasks.named("compileJava") { dependsOn("generateGrammarSource") }

ktlint {
    filter {
        exclude("**/generated/**")
        exclude { it.file.path.contains("/generated-src/antlr/") }
    }
}
