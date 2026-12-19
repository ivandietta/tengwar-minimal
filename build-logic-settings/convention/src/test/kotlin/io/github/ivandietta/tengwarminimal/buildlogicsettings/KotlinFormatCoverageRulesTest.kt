package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KotlinFormatCoverageRulesTest {
    @Test
    fun kotlinFormatCoverageViolation_androidProjectWithoutKotlinFormat_isAViolation() {
        assertEquals(
            ":modules:habits applies com.android.base but does not apply tengwar.kotlin.format, " +
                "so ktlint does not check it. Apply tengwar.kotlin.format, or a convention " +
                "plugin that applies it (ADR-0002).",
            kotlinFormatCoverageViolation(
                projectPath = ":modules:habits",
                hasKotlinBuildScript = true,
                kotlinPlugins = listOf("com.android.base"),
                appliesKotlinFormat = false,
            ),
        )
    }

    @Test
    fun kotlinFormatCoverageViolation_kotlinPluginWithoutBuildScript_isAViolation() {
        val violation = kotlinFormatCoverageViolation(
            projectPath = ":core:model",
            hasKotlinBuildScript = false,
            kotlinPlugins = listOf("org.jetbrains.kotlin.jvm"),
            appliesKotlinFormat = false,
        )

        assertEquals(
            true,
            violation?.startsWith(":core:model applies org.jetbrains.kotlin.jvm but"),
        )
    }

    @Test
    fun kotlinFormatCoverageViolation_onlyABuildScript_isAViolation() {
        val violation = kotlinFormatCoverageViolation(
            projectPath = ":",
            hasKotlinBuildScript = true,
            kotlinPlugins = emptyList(),
            appliesKotlinFormat = false,
        )

        assertEquals(true, violation?.startsWith(": has a Kotlin build script but"))
    }

    @Test
    fun kotlinFormatCoverageViolation_kotlinFormatApplied_isNone() {
        assertNull(
            kotlinFormatCoverageViolation(
                projectPath = ":app",
                hasKotlinBuildScript = true,
                kotlinPlugins = listOf("com.android.base"),
                appliesKotlinFormat = true,
            ),
        )
    }

    @Test
    fun kotlinFormatCoverageViolation_folderWithoutKotlin_isNone() {
        assertNull(
            kotlinFormatCoverageViolation(
                projectPath = ":core",
                hasKotlinBuildScript = false,
                kotlinPlugins = emptyList(),
                appliesKotlinFormat = false,
            ),
        )
    }
}
