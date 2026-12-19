package io.github.ivandietta.tengwarminimal.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jlleitschuh.gradle.ktlint.KtlintExtension

/**
 * `tengwar.kotlin.format`: ktlint checks the project's Kotlin code and build scripts
 * (`ktlintCheck`, which `check` runs) and formats them (`ktlintFormat`). The rules come from the
 * root `.editorconfig`, plus the Compose Rules ruleset. The Android convention plugins apply this
 * one, and the root project applies it for its own build scripts; `checkKotlinFormatCoverage`,
 * from `tengwar.settings`, fails for a project that has Kotlin and does not apply it (ADR-0002).
 */
class KotlinFormatConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jlleitschuh.gradle.ktlint")
            // The version catalog is read when ktlint runs, not when the project is configured.
            extensions.configure<KtlintExtension> {
                version.set(provider { libs.findVersion("ktlint").get().requiredVersion })
            }
            val composeRules = provider { libs.findLibrary("compose-rules-ktlint").get().get() }
            configurations.named(KTLINT_RULESET_CONFIGURATION) {
                dependencies.addLater(composeRules)
            }
        }
    }

    private val Project.libs: VersionCatalog
        get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

    private companion object {
        /** The configuration that the ktlint Gradle plugin reads extra rulesets from. */
        const val KTLINT_RULESET_CONFIGURATION = "ktlintRuleset"
    }
}
