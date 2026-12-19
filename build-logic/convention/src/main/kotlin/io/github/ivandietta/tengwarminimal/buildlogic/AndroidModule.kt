package io.github.ivandietta.tengwarminimal.buildlogic

import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.Lint
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension

/** The SDK levels of every Android module. ADR-0002 gives the reasons. */
internal object SdkLevels {
    const val MIN = 29
    const val TARGET = 37

    // API 37.1: the minor release that current Compose libraries require.
    const val COMPILE = 37
    const val COMPILE_MINOR = 1
}

/**
 * The Java version that Java and Kotlin code compiles for. AGP's built-in Kotlin takes Kotlin's
 * JVM target from `compileOptions`, so this one value sets both.
 */
private val JAVA_VERSION = JavaVersion.VERSION_11

/**
 * The configuration that every Android module shares, application or library: SDK levels, Java
 * version, test runner, Kotlin compiler options, Lint and ktlint.
 */
internal fun Project.configureAndroidModule() {
    pluginManager.apply("tengwar.kotlin.format")
    extensions.configure<CommonExtension> {
        compileSdk {
            version = release(SdkLevels.COMPILE) { minorApiLevel = SdkLevels.COMPILE_MINOR }
        }
        defaultConfig.minSdk = SdkLevels.MIN
        defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        compileOptions.sourceCompatibility = JAVA_VERSION
        compileOptions.targetCompatibility = JAVA_VERSION
        lint.failOnWarnings()
    }
    extensions.configure<KotlinAndroidExtension> {
        // Compiler warnings fail the build, in every source set, tests included. The extra checks
        // add the warnings that K2 leaves out by default, such as an unused variable.
        compilerOptions.allWarningsAsErrors.set(true)
        compilerOptions.extraWarnings.set(true)
    }
}

/**
 * Lint warnings fail the build. The checks that only report a newer version of a dependency, of
 * Gradle or of AGP are off: Dependabot proposes those updates.
 */
private fun Lint.failOnWarnings() {
    warningsAsErrors = true
    disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable")
}
