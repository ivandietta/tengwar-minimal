package io.github.ivandietta.tengwarminimal.buildlogic

import java.io.File
import java.util.Properties
import java.util.jar.JarOutputStream
import java.util.jar.Manifest
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * Runs `licensee` in a sample Android build, an app that depends on a library, with the convention
 * plugins and the Android Gradle and Licensee plugins that TestKit injects. Their external
 * dependencies come from a Maven repository that each test writes, so nothing is downloaded.
 */
class LicenseCheckFunctionalTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun licensee_dependenciesUnderEachAllowedLicense_passes() {
        writeSampleBuild(
            appDependencies = listOf(
                Dependency("apache", "Apache-2.0"),
                Dependency("mit", "MIT"),
                Dependency("bsd2", "BSD-2-Clause"),
            ),
            libraryDependencies = listOf(Dependency("bsd3", "BSD-3-Clause")),
        )

        val result = runLicensee().build()

        assertVariantChecks(result, TaskOutcome.SUCCESS)
    }

    @Test
    fun licensee_libraryModuleDependencyWithALicenseOutsideTheAllowlist_fails() {
        // The library module's dependency reaches the app's check through the app's own.
        writeSampleBuild(
            appDependencies = listOf(Dependency("apache", "Apache-2.0")),
            libraryDependencies = listOf(Dependency("gpl", "GPL-2.0-only")),
        )

        val result = runLicensee().buildAndFail()

        assertVariantChecks(result, TaskOutcome.FAILED)
        assertOutputContains(
            result,
            "$GROUP:gpl:$VERSION\n - ERROR: SPDX identifier 'GPL-2.0-only' is NOT allowed",
        )
    }

    @Test
    fun licensee_dependencyThatDeclaresNoLicense_fails() {
        writeSampleBuild(appDependencies = listOf(Dependency("unlicensed", license = null)))

        val result = runLicensee().buildAndFail()

        assertVariantChecks(result, TaskOutcome.FAILED)
        assertOutputContains(
            result,
            "$GROUP:unlicensed:$VERSION\n - ERROR: Artifact declares no licenses!",
        )
    }

    /** An external dependency of the sample build, with the license its POM declares, if any. */
    private class Dependency(val artifactId: String, val license: String?)

    private fun writeSampleBuild(
        appDependencies: List<Dependency>,
        libraryDependencies: List<Dependency> = emptyList(),
    ) {
        writeFile(
            "settings.gradle.kts",
            """
            dependencyResolutionManagement {
                repositories {
                    maven {
                        url = uri("$REPOSITORY")
                    }
                }
            }

            rootProject.name = "sample"
            include(":app", ":library")
            """,
        )
        // The repository has no Kotlin standard library, which the Kotlin plugin would add to every
        // module.
        writeFile("gradle.properties", "kotlin.stdlib.default.dependency=false")
        writeLocalProperties()
        val appBuildFile = """
            plugins {
                id("tengwar.android.application")
            }

            android {
                namespace = "com.example.sample"
                defaultConfig {
                    applicationId = "com.example.sample"
                }
            }
        """.trimIndent()
        val appImplementations =
            listOf("project(\":library\")") + appDependencies.map(::coordinates)
        writeFile("app/build.gradle.kts", "$appBuildFile\n\n${implementations(appImplementations)}")
        val libraryBuildFile = """
            plugins {
                id("tengwar.android.library")
            }

            android {
                namespace = "com.example.sample.library"
            }
        """.trimIndent()
        val libraryImplementations = libraryDependencies.map(::coordinates)
        writeFile(
            "library/build.gradle.kts",
            "$libraryBuildFile\n\n${implementations(libraryImplementations)}",
        )
        (appDependencies + libraryDependencies).forEach(::publish)
    }

    private fun coordinates(dependency: Dependency): String =
        "\"$GROUP:${dependency.artifactId}:$VERSION\""

    /** A `dependencies` block that adds each of [notations] to `implementation`. */
    private fun implementations(notations: List<String>): String = buildString {
        appendLine("dependencies {")
        notations.forEach { notation -> appendLine("    implementation($notation)") }
        append("}")
    }

    /** Writes [dependency] to the sample's Maven repository: its POM and an empty JAR. */
    private fun publish(dependency: Dependency) {
        val directory = "$REPOSITORY/${GROUP.replace('.', '/')}/${dependency.artifactId}/$VERSION"
        val baseName = "$directory/${dependency.artifactId}-$VERSION"
        // With no URL, Licensee matches a license's name against the SPDX identifiers.
        val licenses = dependency.license?.let { license ->
            "<licenses><license><name>$license</name></license></licenses>"
        }.orEmpty()
        writeFile(
            "$baseName.pom",
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <project xmlns="http://maven.apache.org/POM/4.0.0">
                <modelVersion>4.0.0</modelVersion>
                <groupId>$GROUP</groupId>
                <artifactId>${dependency.artifactId}</artifactId>
                <version>$VERSION</version>
                $licenses
            </project>
            """,
        )
        JarOutputStream(file("$baseName.jar").outputStream(), Manifest()).close()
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

    /** Runs the check of every variant, even after one fails, so that each test sees them all. */
    private fun runLicensee(): GradleRunner = GradleRunner.create()
        .withProjectDir(temporaryFolder.root)
        .withPluginClasspath()
        .withArguments("licensee", "--continue", "--configuration-cache", "--warning-mode=fail")

    private fun writeFile(path: String, content: String) {
        file(path).writeText(content.trimIndent() + "\n")
    }

    private fun file(path: String): File =
        temporaryFolder.root.resolve(path).apply { parentFile.mkdirs() }

    private fun assertVariantChecks(result: BuildResult, outcome: TaskOutcome) {
        assertEquals(outcome, result.task(":app:licenseeAndroidDebug")?.outcome)
        assertEquals(outcome, result.task(":app:licenseeAndroidRelease")?.outcome)
    }

    /** Checks that the output contains [text], whose lines end in `\n` whatever the platform. */
    private fun assertOutputContains(result: BuildResult, text: String) {
        assertTrue(
            "The output does not contain \"$text\":\n${result.output}",
            result.output.replace("\r\n", "\n").contains(text),
        )
    }

    private companion object {
        const val REPOSITORY = "repository"
        const val GROUP = "com.example.licenses"
        const val VERSION = "1.0"
    }
}
