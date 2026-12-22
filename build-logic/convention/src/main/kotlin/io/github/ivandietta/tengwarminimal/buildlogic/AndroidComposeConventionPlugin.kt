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
 * `tengwar.android.compose`: Compose for a module that also applies `tengwar.android.application`
 * or `tengwar.android.library`, in either order. It adds the Compose compiler plugin, turns on the
 * `compose` build feature and adds the Compose BOM, which sets the version of each Compose library
 * the module declares.
 *
 * It also sets up the module's Compose UI tests to run with its unit tests, on Robolectric (brief,
 * section 8): the test libraries, and the module's resources in the unit tests, which Robolectric
 * reads.
 */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            listOf("com.android.application", "com.android.library").forEach { androidPlugin ->
                pluginManager.withPlugin(androidPlugin) { configureCompose() }
            }
        }
    }

    private fun Project.configureCompose() {
        extensions.configure<CommonExtension> {
            buildFeatures.compose = true
            testOptions.unitTests.isIncludeAndroidResources = true
        }
        dependencies {
            val bom = libs.findLibrary("androidx-compose-bom").get()
            "implementation"(platform(bom))
            "androidTestImplementation"(platform(bom))
            "testImplementation"(platform(bom))
            "testImplementation"(libs.findLibrary("androidx-compose-ui-test-junit4").get())
            "testImplementation"(libs.findLibrary("androidx-junit").get())
            "testImplementation"(libs.findLibrary("robolectric").get())
            // The empty activity that a Compose UI test without an activity of its own runs in.
            "debugImplementation"(libs.findLibrary("androidx-compose-ui-test-manifest").get())
        }
    }

    private val Project.libs: VersionCatalog
        get() = extensions.getByType<VersionCatalogsExtension>().named("libs")
}
