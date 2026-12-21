package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.api.IsolatedAction
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.initialization.Settings

/**
 * `tengwar.settings`: the main build's settings plugin. It applies the checks that every project
 * needs, `tengwar.module.boundaries` and `tengwar.kotlin.format.coverage`, before the project's
 * build file runs, without one project configuring another.
 *
 * `gradle.lifecycle.beforeProject` is incubating in Gradle 9, so a Gradle update can change it.
 */
class SettingsConventionPlugin : Plugin<Settings> {
    override fun apply(target: Settings) {
        target.gradle.lifecycle.beforeProject(ApplyProjectChecks())
    }
}

/** Applies the checks of every project to a project. Gradle isolates it per project. */
internal class ApplyProjectChecks : IsolatedAction<Project> {
    override fun execute(target: Project) {
        target.pluginManager.apply(ModuleBoundariesConventionPlugin::class.java)
        target.pluginManager.apply(KotlinFormatCoverageConventionPlugin::class.java)
    }
}
