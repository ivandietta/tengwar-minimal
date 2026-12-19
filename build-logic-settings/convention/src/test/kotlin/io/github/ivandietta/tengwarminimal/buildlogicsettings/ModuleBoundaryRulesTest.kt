package io.github.ivandietta.tengwarminimal.buildlogicsettings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ModuleBoundaryRulesTest {
    @Test
    fun boundaryViolation_moduleOnCore_isAllowed() {
        assertNull(boundaryViolation(HABITS, "implementation", CORE_UI))
    }

    @Test
    fun boundaryViolation_moduleOnItself_isAllowed() {
        assertNull(boundaryViolation(HABITS, "testImplementation", HABITS))
    }

    @Test
    fun boundaryViolation_moduleOnAnotherModule_isAViolation() {
        assertEquals(
            ":modules:habits depends on :modules:screen-time in implementation, but a module " +
                "depends only on :core:* projects, never on another module or on :app (ADR-0001).",
            boundaryViolation(HABITS, "implementation", SCREEN_TIME),
        )
    }

    @Test
    fun boundaryViolation_moduleOnTheApp_isAViolation() {
        assertEquals(
            ":modules:habits depends on :app in testImplementation, but a module depends only on " +
                ":core:* projects, never on another module or on :app (ADR-0001).",
            boundaryViolation(HABITS, "testImplementation", APP),
        )
    }

    @Test
    fun boundaryViolation_moduleOnTheRootProject_isAViolation() {
        assertEquals(
            ":modules:habits depends on : in implementation, but a module depends only on " +
                ":core:* projects, never on another module or on :app (ADR-0001).",
            boundaryViolation(HABITS, "implementation", ":"),
        )
    }

    @Test
    fun boundaryViolation_coreOnCore_isAllowed() {
        assertNull(boundaryViolation(CORE_UI, "api", ":core:modules-api"))
    }

    @Test
    fun boundaryViolation_coreOnAModule_isAViolation() {
        assertEquals(
            ":core:ui depends on :modules:habits in api, but a :core:* project depends only on " +
                "other :core:* projects (ADR-0001).",
            boundaryViolation(CORE_UI, "api", HABITS),
        )
    }

    @Test
    fun boundaryViolation_coreOnTheApp_isAViolation() {
        assertEquals(
            ":core:ui depends on :app in androidTestImplementation, but a :core:* project " +
                "depends only on other :core:* projects (ADR-0001).",
            boundaryViolation(CORE_UI, "androidTestImplementation", APP),
        )
    }

    @Test
    fun boundaryViolation_appOnModulesAndCore_isAllowed() {
        assertNull(boundaryViolation(APP, "implementation", HABITS))
        assertNull(boundaryViolation(APP, "implementation", CORE_UI))
    }

    @Test
    fun boundaryViolation_projectOutsideCoreAndModules_hasNoBoundary() {
        assertNull(boundaryViolation(":benchmark", "implementation", HABITS))
        assertNull(boundaryViolation(":modules-legacy:habits", "implementation", SCREEN_TIME))
    }

    private companion object {
        const val APP = ":app"
        const val CORE_UI = ":core:ui"
        const val HABITS = ":modules:habits"
        const val SCREEN_TIME = ":modules:screen-time"
    }
}
