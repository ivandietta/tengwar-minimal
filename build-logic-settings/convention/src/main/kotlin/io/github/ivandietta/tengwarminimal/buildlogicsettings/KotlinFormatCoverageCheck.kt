package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

/**
 * Fails when the project has Kotlin that ktlint does not check (ADR-0002). The plugin finds it
 * once Gradle has configured the project, so this task only reports it.
 */
@DisableCachingByDefault(because = "It only checks its input and has no output to cache.")
abstract class KotlinFormatCoverageCheck : DefaultTask() {
    /** Why ktlint misses Kotlin in the project; absent when it does not. */
    @get:Input
    @get:Optional
    abstract val violation: Property<String>

    @TaskAction
    fun check() {
        violation.orNull?.let { throw GradleException(it) }
    }
}
