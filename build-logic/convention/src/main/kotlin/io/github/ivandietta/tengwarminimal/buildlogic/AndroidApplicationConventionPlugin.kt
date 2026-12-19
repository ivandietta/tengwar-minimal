package io.github.ivandietta.tengwarminimal.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * `tengwar.android.application`: the app module, with the configuration every Android module
 * shares and the check of the permissions it requests.
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            configureAndroidModule()
            extensions.configure<ApplicationExtension> {
                defaultConfig.targetSdk = SdkLevels.TARGET
            }
            configurePermissionCheck()
        }
    }
}
