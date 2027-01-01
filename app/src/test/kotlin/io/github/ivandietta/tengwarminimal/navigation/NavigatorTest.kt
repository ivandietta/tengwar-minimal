package io.github.ivandietta.tengwarminimal.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {
    @Test
    fun open_anotherScreen_putsItOnTop() {
        val navigator = navigator(HomeKey)

        navigator.open(AllAppsKey)

        assertEquals(listOf(HomeKey, AllAppsKey), navigator.backStack.toList())
    }

    @Test
    fun open_theScreenOnTop_doesNotOpenItTwice() {
        val navigator = navigator(HomeKey, AllAppsKey)

        navigator.open(AllAppsKey)

        assertEquals(listOf(HomeKey, AllAppsKey), navigator.backStack.toList())
    }

    @Test
    fun goBack_fromAScreen_closesIt() {
        val navigator = navigator(HomeKey, AllAppsKey)

        navigator.goBack()

        assertEquals(listOf(HomeKey), navigator.backStack.toList())
    }

    @Test
    fun goBack_fromHome_staysOnHome() {
        val navigator = navigator(HomeKey)

        navigator.goBack()

        assertEquals(listOf(HomeKey), navigator.backStack.toList())
    }

    @Test
    fun returnToHome_userIsLooking_closesTheScreensInTheSameDisplay() {
        val navigator = navigator(HomeKey, AllAppsKey)

        navigator.returnToHome(isLooking = true)

        assertEquals(listOf(HomeKey), navigator.backStack.toList())
        assertEquals(0, navigator.display)
        assertFalse(navigator.isHomeAlone)
    }

    @Test
    fun returnToHome_fromAnotherApp_showsHomeAloneInANewDisplay() {
        val navigator = navigator(HomeKey, AllAppsKey)

        navigator.returnToHome(isLooking = false)

        assertEquals(1, navigator.display)
        assertTrue(navigator.isHomeAlone)
    }

    @Test
    fun returnToHome_onlyHomeOpen_keepsTheDisplay() {
        val navigator = navigator(HomeKey)

        navigator.returnToHome(isLooking = false)

        assertEquals(0, navigator.display)
        assertFalse(navigator.isHomeAlone)
    }

    @Test
    fun closeScreensAboveHome_homeAlone_leavesOnlyHomeOpen() {
        val navigator = navigator(HomeKey, AllAppsKey)
        navigator.returnToHome(isLooking = false)

        navigator.closeScreensAboveHome()

        assertEquals(listOf(HomeKey), navigator.backStack.toList())
        assertFalse(navigator.isHomeAlone)
    }

    private fun navigator(vararg keys: NavKey) = Navigator(NavBackStack(*keys))
}
