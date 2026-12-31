package io.github.ivandietta.tengwarminimal.navigation

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The display, with two test screens: the one of All apps counts its taps, in a saved state. */
@RunWith(AndroidJUnit4::class)
class TengwarNavDisplayTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var cleared = 0

    private val screens = entryProvider<NavKey> {
        entry<HomeKey> { Text("Home") }
        entry<AllAppsKey>(metadata = allAppsTransitions()) {
            viewModel { ClearedViewModel { cleared++ } }
            var taps by rememberSaveable { mutableIntStateOf(0) }
            Text("Taps: $taps", Modifier.clickable { taps++ })
        }
    }

    @Test
    fun backStack_screenOpens_showsIt() {
        val navigator = show(HomeKey)

        composeRule.runOnIdle { navigator.open(AllAppsKey) }

        composeRule.onNodeWithText("Taps: 0").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertDoesNotExist()
    }

    @Test
    fun returnToHome_userIsLooking_movesToHomeWithATransition() {
        val navigator = show(HomeKey, AllAppsKey)

        val showTogether = screensShowTogetherDuring { navigator.returnToHome(isLooking = true) }

        assertTrue(showTogether)
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Taps: 0").assertDoesNotExist()
        assertEquals(1, cleared)
    }

    @Test
    fun returnToHome_fromAnotherApp_showsHomeWithNoTransition() {
        val navigator = show(HomeKey, AllAppsKey)

        val showTogether = screensShowTogetherDuring { navigator.returnToHome(isLooking = false) }

        assertFalse(showTogether)
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Taps: 0").assertDoesNotExist()
        assertEquals(1, cleared)
    }

    @Test
    fun returnToHome_fromAnotherApp_forgetsWhatTheClosedScreenSaved() {
        val navigator = show(HomeKey, AllAppsKey)
        composeRule.onNodeWithText("Taps: 0").performClick()
        composeRule.onNodeWithText("Taps: 1").assertExists()

        composeRule.runOnIdle { navigator.returnToHome(isLooking = false) }
        composeRule.runOnIdle { navigator.open(AllAppsKey) }

        composeRule.onNodeWithText("Taps: 0").assertIsDisplayed()
    }

    @Test
    fun returnToHome_beforeTheScreensAreComposedAgain_forgetsWhatTheClosedScreenSaved() {
        val restoration = StateRestorationTester(composeRule)
        val backStack = NavBackStack<NavKey>(HomeKey, AllAppsKey)
        var navigator = Navigator(backStack)
        restoration.setContent { TengwarNavDisplay(remember { navigator }, screens) }
        composeRule.onNodeWithText("Taps: 0").performClick()
        composeRule.onNodeWithText("Taps: 1").assertExists()

        // As when Android creates the activity again because the user pressed Home.
        navigator = Navigator(backStack).apply { returnToHome(isLooking = false) }
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.runOnIdle { navigator.open(AllAppsKey) }
        composeRule.onNodeWithText("Taps: 0").assertIsDisplayed()
    }

    @Test
    fun screens_composedAgain_keepTheirState() {
        val restoration = StateRestorationTester(composeRule)
        val navigator = Navigator(NavBackStack(HomeKey, AllAppsKey))
        restoration.setContent { TengwarNavDisplay(navigator, screens) }
        composeRule.onNodeWithText("Taps: 0").performClick()
        composeRule.onNodeWithText("Taps: 1").assertExists()

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Taps: 1").assertIsDisplayed()
    }

    private fun show(vararg keys: NavKey): Navigator {
        val navigator = Navigator(NavBackStack(*keys))
        composeRule.setContent { TengwarNavDisplay(navigator, screens) }
        composeRule.waitForIdle()
        return navigator
    }

    /** Whether both screens show on any of the frames of the second after [change]. */
    private fun screensShowTogetherDuring(change: () -> Unit): Boolean {
        composeRule.mainClock.autoAdvance = false
        composeRule.runOnUiThread(change)
        val showTogether = (1..60).count {
            composeRule.mainClock.advanceTimeByFrame()
            exists("Home") && exists("Taps: 0")
        } > 0
        composeRule.mainClock.autoAdvance = true
        return showTogether
    }

    private fun exists(text: String) =
        composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private class ClearedViewModel(private val onClear: () -> Unit) : ViewModel() {
        override fun onCleared() = onClear()
    }
}
