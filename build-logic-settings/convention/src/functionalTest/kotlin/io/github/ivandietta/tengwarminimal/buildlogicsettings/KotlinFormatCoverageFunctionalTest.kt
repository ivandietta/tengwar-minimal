package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Runs `checkKotlinFormatCoverage` in a sample build that applies `tengwar.settings`. The sample
 * cannot apply `tengwar.kotlin.format`, which lives in build-logic: the main build, which applies
 * it to every project, shows that the check passes when it is there.
 */
class KotlinFormatCoverageFunctionalTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun checkKotlinFormatCoverage_projectWithKotlinBuildScript_fails() {
        writeSampleBuild()
        writeFile("library/build.gradle.kts", "plugins {\n    `java-library`\n}")

        val result = runCheckKotlinFormatCoverage().buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task(":library:checkKotlinFormatCoverage")?.outcome)
        assertOutputContains(
            result,
            ":library has a Kotlin build script but does not apply tengwar.kotlin.format",
        )
    }

    @Test
    fun checkKotlinFormatCoverage_projectsWithoutKotlin_pass() {
        writeSampleBuild()

        val result = runCheckKotlinFormatCoverage().build()

        // tengwar.settings applies the check to every project, the root and the folders included.
        listOf(":checkKotlinFormatCoverage", ":library:checkKotlinFormatCoverage").forEach { task ->
            assertEquals(task, TaskOutcome.SUCCESS, result.task(task)?.outcome)
        }
    }

    /** Writes the sample build: a root and a library project, neither with a build file. */
    private fun writeSampleBuild() {
        temporaryFolder.root.resolve("library").mkdirs()
        writeFile(
            "settings.gradle.kts",
            """
            plugins {
                id("tengwar.settings")
            }

            rootProject.name = "sample"
            include(":library")
            """,
        )
    }

    /** Runs the check in every project, even after one fails. */
    private fun runCheckKotlinFormatCoverage(): GradleRunner = GradleRunner.create()
        .withProjectDir(temporaryFolder.root)
        .withPluginClasspath()
        .withArguments(
            "checkKotlinFormatCoverage",
            "--continue",
            "--configuration-cache",
            "--warning-mode=fail",
        )

    private fun writeFile(path: String, content: String) {
        temporaryFolder.root.resolve(path).apply { parentFile.mkdirs() }
            .writeText(content.trimIndent() + "\n")
    }

    private fun assertOutputContains(result: BuildResult, text: String) {
        assertTrue(
            "The output does not contain \"$text\":\n${result.output}",
            result.output.contains(text),
        )
    }
}
