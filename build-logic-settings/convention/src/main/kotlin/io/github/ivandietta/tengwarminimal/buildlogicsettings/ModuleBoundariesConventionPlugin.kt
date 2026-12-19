package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.listProperty
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.language.base.plugins.LifecycleBasePlugin

/**
 * `tengwar.module.boundaries`: `checkModuleBoundaries` fails when the project declares a
 * dependency, in any configuration, tests included, that crosses a module boundary (ADR-0001).
 * `check` depends on it. `tengwar.settings` applies this plugin to every project.
 */
class ModuleBoundariesConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply(LifecycleBasePlugin::class.java)
        val projectPath = target.path
        val boundaryViolations = target.objects.listProperty<String>()
        // Only the project's own declarations: what a dependency brings in is checked where it is
        // declared.
        target.configurations.configureEach {
            val configurationName = name
            dependencies.withType<ProjectDependency>().configureEach {
                val violation = boundaryViolation(projectPath, configurationName, path)
                if (violation != null) boundaryViolations.add(violation)
            }
        }
        val checkModuleBoundaries = target.tasks.register<ModuleBoundariesCheck>("checkModuleBoundaries") {
            group = LifecycleBasePlugin.VERIFICATION_GROUP
            description = "Checks that the project's dependencies respect the module boundaries (ADR-0001)."
            violations.set(boundaryViolations)
        }
        target.tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) {
            dependsOn(checkModuleBoundaries)
        }
    }
}
