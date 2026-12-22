package io.github.ivandietta.tengwarminimal.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * `tengwar.android.hilt`: Hilt for a module that also applies `tengwar.android.application` or
 * `tengwar.android.library`, in either order. It adds the KSP and Hilt Gradle plugins, the Hilt
 * library, and Hilt's annotation processor, which KSP runs: kapt does not work with AGP's built-in
 * Kotlin (ADR-0002).
 *
 * Hilt 2.61 reads Kotlin metadata with kotlin-metadata-jvm 2.3.21, which cannot read what Kotlin
 * 2.5 writes, so the processor's classpath takes the version of kotlin-metadata-jvm that matches
 * the catalog's Kotlin (google/dagger#5415). Remove the constraint, and the `kotlin-metadata-jvm`
 * alias in the version catalog, once Hilt asks for that version or a later one itself:
 * `./gradlew :app:dependencyInsight --configuration kspDebugKotlinProcessorClasspath --dependency
 * kotlin-metadata-jvm` then no longer gives "By constraint" as a reason.
 */
class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
                pluginManager.withPlugin(androidPlugin) { configureHilt() }
            }
        }
    }

    private fun Project.configureHilt() {
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        dependencies {
            "implementation"(libs.findLibrary("hilt-android").get())
            "ksp"(libs.findLibrary("hilt-compiler").get())
            constraints.add("ksp", libs.findLibrary("kotlin-metadata-jvm").get())
        }
    }

    private val Project.libs: VersionCatalog
        get() = extensions.getByType<VersionCatalogsExtension>().named("libs")
}
