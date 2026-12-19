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
 * Runs `checkPermissions` in a sample Android build, an app that depends on a library, each with a
 * test APK, with the convention plugins and the Android Gradle plugin that TestKit injects.
 */
class PermissionCheckFunctionalTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun checkPermissions_unlistedPermissionFromALibrary_fails() {
        writeSampleBuild(libraryPermissions = listOf(CAMERA))

        val result = runCheckPermissions().buildAndFail()

        assertVariantChecks(result, TaskOutcome.FAILED)
        assertOutputContains(result, "$CAMERA is not in app/allowed-permissions.txt.")
        assertOutputContains(
            result,
            "app/build/outputs/logs/manifest-merger-debug-report.txt shows",
        )
        assertOutputContains(
            result,
            "app/build/outputs/logs/manifest-merger-release-report.txt shows",
        )
    }

    @Test
    fun checkPermissions_internetInTheAppManifest_fails() {
        writeSampleBuild(appPermissions = listOf(INTERNET))

        val result = runCheckPermissions().buildAndFail()

        assertVariantChecks(result, TaskOutcome.FAILED)
        assertOutputContains(result, "$INTERNET: Tengwar Minimal never has network access")
    }

    @Test
    fun checkPermissions_permissionListedWithTheApplicationIdPlaceholder_passes() {
        // The debug variant has an application ID of its own, so the placeholder must follow it.
        writeSampleBuild(
            libraryPermissions = listOf("\${applicationId}.LIBRARY_PERMISSION"),
            allowlist = "# The sample library.\n\${applicationId}.LIBRARY_PERMISSION\n",
        )

        val result = runCheckPermissions().build()

        assertVariantChecks(result, TaskOutcome.SUCCESS)
    }

    @Test
    fun checkPermissions_internetInTheAppTestManifest_fails() {
        writeSampleBuild(appTestPermissions = listOf(INTERNET))

        val result = runCheckPermissions().buildAndFail()

        assertEquals(
            TaskOutcome.FAILED,
            result.task(":app:checkDebugAndroidTestPermissions")?.outcome,
        )
        assertVariantChecks(result, TaskOutcome.SUCCESS)
        assertOutputContains(
            result,
            "The merged manifest of the debugAndroidTest APK of :app requests permissions",
        )
        assertOutputContains(result, "- $INTERNET: Tengwar Minimal never has network access")
        assertOutputContains(
            result,
            "declare it in app/src/androidTest/AndroidManifest.xml with tools:node=\"remove\".",
        )
    }

    @Test
    fun checkPermissions_queryAllPackagesInALibraryTestManifest_fails() {
        writeSampleBuild(libraryTestPermissions = listOf(QUERY_ALL_PACKAGES))

        val result = runCheckPermissions().buildAndFail()

        assertEquals(
            TaskOutcome.FAILED,
            result.task(":library:checkDebugAndroidTestPermissions")?.outcome,
        )
        assertOutputContains(
            result,
            "The merged manifest of the debugAndroidTest APK of :library requests",
        )
        assertOutputContains(
            result,
            "- $QUERY_ALL_PACKAGES: Tengwar Minimal finds the apps it lists",
        )
        assertOutputContains(
            result,
            "declare it in library/src/androidTest/AndroidManifest.xml with tools:node=",
        )
    }

    @Test
    fun checkPermissions_unlistedPermissionInTheTestManifests_passes() {
        writeSampleBuild(
            appTestPermissions = listOf(CAMERA),
            libraryTestPermissions = listOf(CAMERA),
        )

        val result = runCheckPermissions().build()

        assertVariantChecks(result, TaskOutcome.SUCCESS)
        assertEquals(
            TaskOutcome.SUCCESS,
            result.task(":app:checkDebugAndroidTestPermissions")?.outcome,
        )
        assertEquals(
            TaskOutcome.SUCCESS,
            result.task(":library:checkDebugAndroidTestPermissions")?.outcome,
        )
    }

    private fun writeSampleBuild(
        appPermissions: List<String> = emptyList(),
        libraryPermissions: List<String> = emptyList(),
        appTestPermissions: List<String> = emptyList(),
        libraryTestPermissions: List<String> = emptyList(),
        allowlist: String = "",
    ) {
        writeFile(
            "settings.gradle.kts",
            """
            rootProject.name = "sample"
            include(":app", ":library")
            """,
        )
        // The sample build declares no repositories, so it leaves out the Kotlin standard library
        // that the Kotlin plugin would add to every module.
        writeFile("gradle.properties", "kotlin.stdlib.default.dependency=false")
        writeLocalProperties()
        writeFile(
            "app/build.gradle.kts",
            """
            plugins {
                id("tengwar.android.application")
            }

            android {
                namespace = "com.example.sample"
                defaultConfig {
                    applicationId = "com.example.sample"
                }
                buildTypes {
                    debug {
                        applicationIdSuffix = ".debug"
                    }
                }
            }

            dependencies {
                implementation(project(":library"))
            }
            """,
        )
        writeFile("app/src/main/AndroidManifest.xml", manifest(appPermissions))
        writeFile("app/src/androidTest/AndroidManifest.xml", manifest(appTestPermissions))
        writeFile("app/allowed-permissions.txt", allowlist)
        writeFile(
            "library/build.gradle.kts",
            """
            plugins {
                id("tengwar.android.library")
            }

            android {
                namespace = "com.example.sample.library"
            }
            """,
        )
        writeFile("library/src/main/AndroidManifest.xml", manifest(libraryPermissions))
        writeFile("library/src/androidTest/AndroidManifest.xml", manifest(libraryTestPermissions))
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

    /** Runs every check, even after one fails, so that each test sees them all. */
    private fun runCheckPermissions(): GradleRunner = GradleRunner.create()
        .withProjectDir(temporaryFolder.root)
        .withPluginClasspath()
        .withArguments(
            "checkPermissions",
            "--continue",
            "--configuration-cache",
            "--warning-mode=fail",
        )

    private fun writeFile(path: String, content: String) {
        file(path).writeText(content.trimIndent() + "\n")
    }

    private fun file(path: String): File =
        temporaryFolder.root.resolve(path).apply { parentFile.mkdirs() }

    private fun manifest(permissions: List<String>): String = buildString {
        appendLine("""<manifest xmlns:android="http://schemas.android.com/apk/res/android">""")
        permissions.forEach { permission ->
            appendLine("""    <uses-permission android:name="$permission" />""")
        }
        append("</manifest>")
    }

    private fun assertVariantChecks(result: BuildResult, outcome: TaskOutcome) {
        assertEquals(outcome, result.task(":app:checkDebugPermissions")?.outcome)
        assertEquals(outcome, result.task(":app:checkReleasePermissions")?.outcome)
    }

    private fun assertOutputContains(result: BuildResult, text: String) {
        assertTrue(
            "The output does not contain \"$text\":\n${result.output}",
            result.output.contains(text),
        )
    }

    private companion object {
        const val CAMERA = "android.permission.CAMERA"
        const val INTERNET = "android.permission.INTERNET"
        const val QUERY_ALL_PACKAGES = "android.permission.QUERY_ALL_PACKAGES"
    }
}
