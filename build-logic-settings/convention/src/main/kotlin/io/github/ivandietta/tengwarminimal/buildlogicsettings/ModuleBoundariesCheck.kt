package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/**
 * Fails when the project declares a dependency that crosses a module boundary (ADR-0001). The
 * plugin finds them while Gradle configures the project, so this task only reports them.
 */
@DisableCachingByDefault(because = "It only checks its inputs and has no output to cache.")
abstract class ModuleBoundariesCheck : DefaultTask() {
    /** One message for each dependency that crosses a boundary. */
    @get:Input
    abstract val violations: ListProperty<String>

    @TaskAction
    fun check() {
        val found = violations.get()
        if (found.isNotEmpty()) throw GradleException(found.joinToString("\n"))
    }
}
