package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.api.IsolatedAction
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.initialization.Settings

/**
 * `tengwar.settings`: the main build's settings plugin. It applies `tengwar.module.boundaries` to
 * every project, before the project's build file runs, without one project configuring another.
 */
class SettingsConventionPlugin : Plugin<Settings> {
    override fun apply(target: Settings) {
        target.gradle.lifecycle.beforeProject(ApplyModuleBoundaries())
    }
}

/** Applies [ModuleBoundariesConventionPlugin] to a project. Gradle isolates it per project. */
internal class ApplyModuleBoundaries : IsolatedAction<Project> {
    override fun execute(target: Project) {
        target.pluginManager.apply(ModuleBoundariesConventionPlugin::class.java)
    }
}
