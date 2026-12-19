package io.github.ivandietta.tengwarminimal.buildlogicsettings

private const val CORE_PREFIX = ":core:"
private const val MODULES_PREFIX = ":modules:"

/**
 * Why the dependency that [projectPath] declares in [configuration] on [dependencyPath] crosses a
 * module boundary, or null when it does not. ADR-0001 sets the boundaries: a `:modules:*` project
 * depends only on `:core:*` projects, and a `:core:*` project only on other `:core:*` projects.
 * A project may depend on itself, and the other projects, such as `:app`, have no boundary.
 */
internal fun boundaryViolation(
    projectPath: String,
    configuration: String,
    dependencyPath: String,
): String? {
    val boundary = when {
        dependencyPath == projectPath || dependencyPath.startsWith(CORE_PREFIX) -> return null

        projectPath.startsWith(MODULES_PREFIX) ->
            "a module depends only on :core:* projects, never on another module or on :app"

        projectPath.startsWith(CORE_PREFIX) ->
            "a :core:* project depends only on other :core:* projects"

        else -> return null
    }
    return "$projectPath depends on $dependencyPath in $configuration, but $boundary (ADR-0001)."
}
