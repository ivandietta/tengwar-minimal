package io.github.ivandietta.tengwarminimal.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

/**
 * `tengwar.android.application`: the app module, with the configuration every Android module
 * shares, the checks of the permissions that it and its test APK request, and the check of the
 * licenses of the libraries it packages.
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            configureAndroidModule()
            extensions.configure<ApplicationExtension> {
                defaultConfig.targetSdk = SdkLevels.TARGET
            }
            configurePermissionChecks(extensions.getByType<ApplicationAndroidComponentsExtension>())
            configureLicenseCheck()
        }
    }
}
