package io.github.ivandietta.tengwarminimal.buildlogic

import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

/**
 * `tengwar.android.library`: a `:core:*` or `:modules:*` library, with the configuration every
 * Android module shares and the check of the permissions its test APK requests.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")
            configureAndroidModule()
            extensions.configure<LibraryExtension> {
                // A library runs with the target SDK of the app that includes it. These set the
                // one that its instrumented tests and Lint use.
                testOptions.targetSdk = SdkLevels.TARGET
                lint.targetSdk = SdkLevels.TARGET
            }
            configurePermissionChecks(extensions.getByType<LibraryAndroidComponentsExtension>())
        }
    }
}
