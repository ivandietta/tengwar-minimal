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
 * Runs `checkModuleBoundaries` in a sample build that applies `tengwar.settings`, with an app, a
 * core project and two modules. They are plain Java libraries: the check reads only the
 * dependencies a build file declares.
 */
class ModuleBoundariesFunctionalTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun checkModuleBoundaries_moduleOnAnotherModule_fails() {
        writeSampleBuild(
            HABITS to dependencies("implementation(project(\":modules:screen-time\"))"),
        )

        val result = runCheckModuleBoundaries().buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task("$HABITS:checkModuleBoundaries")?.outcome)
        assertOutputContains(
            result,
            ":modules:habits depends on :modules:screen-time in implementation, but",
        )
    }

    @Test
    fun checkModuleBoundaries_moduleTestsOnTheApp_fail() {
        writeSampleBuild(HABITS to dependencies("testImplementation(project(\":app\"))"))

        val result = runCheckModuleBoundaries().buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task("$HABITS:checkModuleBoundaries")?.outcome)
        assertOutputContains(result, ":modules:habits depends on :app in testImplementation, but")
    }

    @Test
    fun checkModuleBoundaries_coreOnAModule_fails() {
        writeSampleBuild(CORE_UI to dependencies("api(project(\":modules:habits\"))"))

        val result = runCheckModuleBoundaries().buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task("$CORE_UI:checkModuleBoundaries")?.outcome)
        assertOutputContains(result, ":core:ui depends on :modules:habits in api, but")
    }

    @Test
    fun checkModuleBoundaries_dependencyThroughAProvider_fails() {
        writeSampleBuild(
            HABITS to
                dependencies("implementation(provider { project(\":modules:screen-time\") })"),
        )

        val result = runCheckModuleBoundaries().buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task("$HABITS:checkModuleBoundaries")?.outcome)
        assertOutputContains(
            result,
            ":modules:habits depends on :modules:screen-time in implementation, but",
        )
    }

    @Test
    fun checkModuleBoundaries_dependencyAddedLater_fails() {
        writeSampleBuild(
            HABITS to """
                val screenTime = dependencies.project(":modules:screen-time")
                configurations.implementation {
                    dependencies.addLater(provider { screenTime })
                }
            """,
        )

        val result = runCheckModuleBoundaries().buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task("$HABITS:checkModuleBoundaries")?.outcome)
        assertOutputContains(
            result,
            ":modules:habits depends on :modules:screen-time in implementation, but",
        )
    }

    @Test
    fun checkModuleBoundaries_testSuiteOnAModule_fails() {
        writeSampleBuild(
            HABITS to """
                testing {
                    suites {
                        named<JvmTestSuite>("test") {
                            dependencies {
                                implementation(project(":modules:screen-time"))
                            }
                        }
                    }
                }
            """,
        )

        val result = runCheckModuleBoundaries().buildAndFail()

        assertEquals(TaskOutcome.FAILED, result.task("$HABITS:checkModuleBoundaries")?.outcome)
        assertOutputContains(
            result,
            ":modules:habits depends on :modules:screen-time in testImplementation, but",
        )
    }

    @Test
    fun checkModuleBoundaries_dependenciesWithinTheBoundaries_pass() {
        writeSampleBuild(
            APP to dependencies(
                "implementation(project(\":modules:habits\"))",
                "implementation(project(\":core:ui\"))",
            ),
            HABITS to dependencies("implementation(project(\":core:ui\"))"),
        )

        val result = runCheckModuleBoundaries().build()

        // tengwar.settings applies the check to every project, the root and the folders included.
        listOf(":", APP, ":core", CORE_UI, ":modules", HABITS, SCREEN_TIME).forEach { project ->
            val task = if (project ==
                ":"
            ) {
                ":checkModuleBoundaries"
            } else {
                "$project:checkModuleBoundaries"
            }
            assertEquals(task, TaskOutcome.SUCCESS, result.task(task)?.outcome)
        }
    }

    /**
     * Writes the sample build: four Java libraries, each with the build file body given for it, if
     * any, after its plugins block.
     */
    private fun writeSampleBuild(vararg buildFileBodies: Pair<String, String>) {
        writeFile(
            "settings.gradle.kts",
            """
            plugins {
                id("tengwar.settings")
            }

            rootProject.name = "sample"
            include("$APP", "$CORE_UI", "$HABITS", "$SCREEN_TIME")
            """,
        )
        val bodies = buildFileBodies.toMap()
        listOf(APP, CORE_UI, HABITS, SCREEN_TIME).forEach { project ->
            val buildFile = project.removePrefix(":").replace(':', '/') + "/build.gradle.kts"
            val body = bodies[project].orEmpty().trimIndent()
            writeFile(buildFile, "plugins {\n    `java-library`\n}\n\n$body")
        }
    }

    /** A dependencies block with [declarations], one per line. */
    private fun dependencies(vararg declarations: String): String =
        declarations.joinToString("", prefix = "dependencies {\n", postfix = "}") { "    $it\n" }

    /** Runs the check in every project, even after one fails. */
    private fun runCheckModuleBoundaries(): GradleRunner = GradleRunner.create()
        .withProjectDir(temporaryFolder.root)
        .withPluginClasspath()
        .withArguments(
            "checkModuleBoundaries",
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

    private companion object {
        const val APP = ":app"
        const val CORE_UI = ":core:ui"
        const val HABITS = ":modules:habits"
        const val SCREEN_TIME = ":modules:screen-time"
    }
}
