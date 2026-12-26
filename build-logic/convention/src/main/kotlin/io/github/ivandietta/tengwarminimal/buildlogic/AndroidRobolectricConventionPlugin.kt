package io.github.ivandietta.tengwarminimal.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * `tengwar.android.robolectric`: unit tests that run on Robolectric, for a module that also applies
 * `tengwar.android.application` or `tengwar.android.library`, in either order. It adds the test
 * libraries, and includes the module's merged manifest and resources in its unit tests, which
 * Robolectric reads (ADR-0002).
 */
class AndroidRobolectricConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
                pluginManager.withPlugin(androidPlugin) { configureRobolectric() }
            }
        }
    }

    private fun Project.configureRobolectric() {
        extensions.configure<CommonExtension> {
            testOptions.unitTests.isIncludeAndroidResources = true
        }
        dependencies {
            "testImplementation"(libs.findLibrary("androidx-junit").get())
            "testImplementation"(libs.findLibrary("robolectric").get())
        }
    }

    private val Project.libs: VersionCatalog
        get() = extensions.getByType<VersionCatalogsExtension>().named("libs")
}
