package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.register
import org.gradle.language.base.plugins.LifecycleBasePlugin

/**
 * `tengwar.kotlin.format.coverage`: `checkKotlinFormatCoverage` fails when the project has Kotlin,
 * a Kotlin build script or a plugin that compiles Kotlin, and does not apply
 * `tengwar.kotlin.format`, so ktlint would not check it. `check` depends on it. `tengwar.settings`
 * applies this plugin to every project.
 *
 * `tengwar.kotlin.format` cannot come from `tengwar.settings` itself: a settings plugin cannot see
 * the Kotlin and Android Gradle plugins, which the ktlint Gradle plugin needs, so build-logic
 * applies it and this check makes sure no project is left out (ADR-0002).
 */
class KotlinFormatCoverageConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply(LifecycleBasePlugin::class.java)
        val projectPath = target.path
        val pluginManager = target.pluginManager
        val kotlinBuildScript = target.layout.projectDirectory.file("build.gradle.kts").asFile
        // Read when the task's input is computed, once the build file and plugins have run.
        val coverageViolation = target.provider {
            kotlinFormatCoverageViolation(
                projectPath = projectPath,
                hasKotlinBuildScript = kotlinBuildScript.exists(),
                kotlinPlugins = KOTLIN_PLUGIN_IDS.filter { pluginManager.hasPlugin(it) },
                appliesKotlinFormat = pluginManager.hasPlugin(KOTLIN_FORMAT_PLUGIN_ID),
            )
        }
        val checkKotlinFormatCoverage =
            target.tasks.register<KotlinFormatCoverageCheck>("checkKotlinFormatCoverage") {
                group = LifecycleBasePlugin.VERIFICATION_GROUP
                description = "Checks that ktlint checks the project's Kotlin code (ADR-0002)."
                violation.set(coverageViolation)
            }
        target.tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) {
            dependsOn(checkKotlinFormatCoverage)
        }
    }
}
