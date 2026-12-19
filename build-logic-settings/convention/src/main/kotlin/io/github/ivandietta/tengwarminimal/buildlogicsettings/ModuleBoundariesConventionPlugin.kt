package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.register
import org.gradle.language.base.plugins.LifecycleBasePlugin

/**
 * `tengwar.module.boundaries`: `checkModuleBoundaries` fails when the project declares a
 * dependency, in any configuration, tests included, that crosses a module boundary (ADR-0001).
 * `check` depends on it. `tengwar.settings` applies this plugin to every project.
 *
 * The check reads each configuration's dependencies after the build files and plugins have run,
 * so it also sees the ones added lazily: through a provider, with `addLater`, or in a JVM test
 * suite. It does not see a dependency that a `withDependencies` or `defaultDependencies` action
 * adds, since Gradle runs those actions only when a classpath resolves.
 */
class ModuleBoundariesConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply(LifecycleBasePlugin::class.java)
        val projectPath = target.path
        val configurations = target.configurations
        // Read when the task's input is computed, not as dependencies are added. Iterating each
        // set in full realizes the dependencies added lazily; withType<ProjectDependency>() would
        // miss those of a JVM test suite. Only the project's own declarations: what a dependency
        // brings in is checked where it is declared.
        val boundaryViolations = target.provider {
            configurations.flatMap { configuration ->
                configuration.dependencies.toList().filterIsInstance<ProjectDependency>()
                    .mapNotNull { dependency ->
                        boundaryViolation(projectPath, configuration.name, dependency.path)
                    }
            }
        }
        val checkModuleBoundaries =
            target.tasks.register<ModuleBoundariesCheck>("checkModuleBoundaries") {
                group = LifecycleBasePlugin.VERIFICATION_GROUP
                description =
                    "Checks that the project's dependencies respect the module boundaries (ADR-0001)."
                violations.set(boundaryViolations)
            }
        target.tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) {
            dependsOn(checkModuleBoundaries)
        }
    }
}
