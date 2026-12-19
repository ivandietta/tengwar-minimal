package io.github.ivandietta.tengwarminimal.buildlogic

import java.io.File
import java.util.Properties
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Runs ktlint through `tengwar.kotlin.format` in a sample Android library, which gets it from
 * `tengwar.android.library`, with the main build's version catalog. The sample build downloads
 * ktlint and Compose Rules from Maven Central the first time.
 */
class KotlinFormatFunctionalTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun ktlintCheck_misformattedCodeAndBuildScript_failsAndKtlintFormatFixesThem() {
        writeSampleBuild()
        writeFile(
            SOURCE_FILE,
            "package com.example.sample\n\nfun  greeting( ) : String { return \"Hi\" }",
        )
        file(BUILD_FILE).appendText("val  extra=1\n")

        val failed = runGradle("ktlintCheck").buildAndFail()

        assertEquals(TaskOutcome.FAILED, failed.task(":library:ktlintMainSourceSetCheck")?.outcome)
        assertEquals(TaskOutcome.FAILED, failed.task(":library:ktlintKotlinScriptCheck")?.outcome)
        assertOutputContains(failed, "Greeting.kt:3:4 Single space expected after the fun keyword")

        runGradle("ktlintFormat").build()
        val passed = runGradle("ktlintCheck").build()

        assertEquals(TaskOutcome.SUCCESS, passed.task(":library:ktlintCheck")?.outcome)
        assertEquals(
            "package com.example.sample\n\nfun greeting(): String = \"Hi\"\n",
            file(SOURCE_FILE).readText(),
        )
        assertTrue(file(BUILD_FILE).readText().endsWith("val extra = 1\n"))
    }

    @Test
    fun ktlintCheck_composableWithParametersOutOfOrder_failsWithComposeRules() {
        writeSampleBuild()
        writeFile(
            "library/src/main/kotlin/com/example/sample/Label.kt",
            """
            package com.example.sample

            annotation class Composable

            class Modifier {
                companion object : Modifier()
            }

            @Composable
            fun Label(modifier: Modifier = Modifier, text: String) {
                println("${'$'}modifier ${'$'}text")
            }
            """,
        )

        val result = runGradle("ktlintCheck").buildAndFail()

        // compose:param-order-check. The console report leaves out the rule's ID.
        assertOutputContains(result, "Parameters in a composable function should be ordered")
    }

    /**
     * Writes the sample build: an Android library that applies `tengwar.android.library`, with the
     * main build's version catalog and Maven Central, from which ktlint resolves its own
     * libraries.
     */
    private fun writeSampleBuild() {
        val versionCatalog = System.getProperty("versionCatalogFile").orEmpty()
        check(versionCatalog.isNotEmpty()) { "The build passes in the version catalog's path." }
        writeFile(
            "settings.gradle.kts",
            """
            dependencyResolutionManagement {
                repositories {
                    mavenCentral()
                }
                versionCatalogs {
                    create("libs") {
                        from(files("${versionCatalog.replace('\\', '/')}"))
                    }
                }
            }

            rootProject.name = "sample"
            include(":library")
            """,
        )
        writeLocalProperties()
        writeFile(
            BUILD_FILE,
            """
            plugins {
                id("tengwar.android.library")
            }

            android {
                namespace = "com.example.sample"
            }
            """,
        )
    }

    /** Points the sample build to the Android SDK that the build passes in, as Android Studio does. */
    private fun writeLocalProperties() {
        val sdkDirectory = System.getProperty("androidSdkDirectory").orEmpty()
        check(sdkDirectory.isNotEmpty()) {
            "The functional tests build Android projects: set ANDROID_HOME, or sdk.dir in the " +
                "repository's local.properties."
        }
        file("local.properties").writer().use { writer ->
            Properties().apply { setProperty("sdk.dir", sdkDirectory) }.store(writer, null)
        }
    }

    /** Runs [task] in every project, even after one fails. */
    private fun runGradle(task: String): GradleRunner = GradleRunner.create()
        .withProjectDir(temporaryFolder.root)
        .withPluginClasspath()
        .withArguments(task, "--continue", "--configuration-cache", "--warning-mode=fail")

    private fun writeFile(path: String, content: String) {
        file(path).writeText(content.trimIndent() + "\n")
    }

    private fun file(path: String): File =
        temporaryFolder.root.resolve(path).apply { parentFile.mkdirs() }

    private fun assertOutputContains(result: BuildResult, text: String) {
        assertTrue(
            "The output does not contain \"$text\":\n${result.output}",
            result.output.contains(text),
        )
    }

    private companion object {
        const val BUILD_FILE = "library/build.gradle.kts"
        const val SOURCE_FILE = "library/src/main/kotlin/com/example/sample/Greeting.kt"
    }
}
