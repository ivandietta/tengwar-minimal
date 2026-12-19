package io.github.ivandietta.tengwarminimal.buildlogicsettings

/** The plugin that runs ktlint in a project, from build-logic (ADR-0002). */
internal const val KOTLIN_FORMAT_PLUGIN_ID = "tengwar.kotlin.format"

/** Plugins that give a project Kotlin code: AGP 9 compiles Kotlin in every Android project. */
internal val KOTLIN_PLUGIN_IDS = listOf(
    "com.android.base",
    "org.jetbrains.kotlin.jvm",
    "org.jetbrains.kotlin.android",
    "org.jetbrains.kotlin.multiplatform",
    "org.gradle.kotlin.kotlin-dsl",
)

/**
 * Why ktlint misses Kotlin in [projectPath], or null when it does not. A project has Kotlin when
 * it has a Kotlin build script ([hasKotlinBuildScript]) or applies one of [KOTLIN_PLUGIN_IDS]
 * ([kotlinPlugins], the ones it applies). Such a project must apply `tengwar.kotlin.format`
 * ([appliesKotlinFormat]), directly or through a convention plugin.
 */
internal fun kotlinFormatCoverageViolation(
    projectPath: String,
    hasKotlinBuildScript: Boolean,
    kotlinPlugins: List<String>,
    appliesKotlinFormat: Boolean,
): String? {
    val kotlin = when {
        appliesKotlinFormat -> return null
        kotlinPlugins.isNotEmpty() -> "applies ${kotlinPlugins.joinToString()}"
        hasKotlinBuildScript -> "has a Kotlin build script"
        else -> return null
    }
    return "$projectPath $kotlin but does not apply $KOTLIN_FORMAT_PLUGIN_ID, so ktlint does not " +
        "check it. Apply $KOTLIN_FORMAT_PLUGIN_ID, or a convention plugin that applies it (ADR-0002)."
}
