package io.github.ivandietta.tengwarminimal

import android.app.Application
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Process
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties.PaneTitle
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowRoleManager

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS")
class MainActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val application: Application = ApplicationProvider.getApplicationContext()
    private val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)

    @Test
    fun homeIntent_resolvesToTheActivity() {
        val resolved = application.packageManager
            .resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)

        assertEquals(MainActivity::class.java.name, resolved?.activityInfo?.name)
    }

    @Test
    fun back_asTheHomeApp_staysOnHome() {
        chooseItAsTheHomeApp()

        ActivityScenario.launch(MainActivity::class.java).use { assertFalse(it.backCloses()) }
    }

    @Test
    fun back_whenItIsNotTheHomeApp_leavesTheApp() {
        ActivityScenario.launch(MainActivity::class.java).use { assertTrue(it.backCloses()) }
    }

    @Test
    fun back_onceChosenAsTheHomeApp_staysOnHome() {
        ActivityScenario.launch(MainActivity::class.java).use {
            it.moveToState(Lifecycle.State.CREATED)
            chooseItAsTheHomeApp()
            it.moveToState(Lifecycle.State.RESUMED)

            assertFalse(it.backCloses())
        }
    }

    @Test
    fun back_onceAnotherHomeAppIsChosen_leavesTheApp() {
        chooseItAsTheHomeApp()

        ActivityScenario.launch(MainActivity::class.java).use {
            it.moveToState(Lifecycle.State.CREATED)
            chooseAnotherHomeApp()
            it.moveToState(Lifecycle.State.RESUMED)

            assertTrue(it.backCloses())
        }
    }

    @Test
    fun back_fromAllApps_returnsToHome() {
        ActivityScenario.launch(MainActivity::class.java).use {
            openAllApps()

            assertFalse(it.backCloses())
            assertAllAppsIsOpen(false)
        }
    }

    @Test
    fun recreated_withAllAppsOpen_staysThere() {
        ActivityScenario.launch(MainActivity::class.java).use {
            openAllApps()

            it.recreate()

            assertAllAppsIsOpen(true)
        }
    }

    @Test
    fun homeIntent_withAllAppsOpen_returnsToHome() {
        ActivityScenario.launch(MainActivity::class.java).use {
            openAllApps()

            it.onActivity { activity ->
                InstrumentationRegistry.getInstrumentation()
                    .callActivityOnNewIntent(activity, homeIntent)
            }

            assertAllAppsIsOpen(false)
        }
    }

    @Test
    fun homeIntent_whileLookingAtAllApps_closesItWithItsTransition() {
        Robolectric.buildActivity(MainActivity::class.java).use {
            it.setup().windowFocusChanged(true)
            openAllApps()
            composeRule.mainClock.autoAdvance = false

            it.pause().newIntent(homeIntent).resume()
            composeRule.waitForIdle()

            composeRule.mainClock.advanceTimeBy(100)
            assertAllAppsIsOpen(true)
            composeRule.mainClock.advanceTimeBy(900)
            assertAllAppsIsOpen(false)
        }
    }

    @Test
    fun homeIntent_rightAfterOpeningAnApp_showsHomeAtOnce() {
        Robolectric.buildActivity(MainActivity::class.java).use {
            it.setup().windowFocusChanged(true)
            openAllApps()
            composeRule.mainClock.autoAdvance = false

            // The app that opened has the focus, and Android hasn't stopped this activity yet.
            it.pause().windowFocusChanged(false).newIntent(homeIntent).resume()
            composeRule.waitForIdle()

            composeRule.mainClock.advanceTimeBy(100)
            assertAllAppsIsOpen(false)
        }
    }

    @Test
    fun homeIntent_whileTheActivityIsCreatedAgain_returnsToHome() {
        val savedState = Bundle()
        Robolectric.buildActivity(MainActivity::class.java).use {
            it.setup()
            openAllApps()
            it.pause().stop().saveInstanceState(savedState)
        }

        // Android closed the process while another app was in front, and the user presses Home: the
        // intent arrives before the activity shows anything.
        Robolectric.buildActivity(MainActivity::class.java).use {
            it.create(savedState).start().restoreInstanceState(savedState)
            it.newIntent(homeIntent).resume().visible()

            assertAllAppsIsOpen(false)
        }
    }

    /** Opens All apps with TalkBack's action, which Home has whether or not it shows the hint. */
    private fun openAllApps() {
        composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .onFirst()
            .performCustomAccessibilityActionWithLabel("All apps")
        assertAllAppsIsOpen(true)
    }

    private fun assertAllAppsIsOpen(isOpen: Boolean) {
        composeRule.onAllNodes(SemanticsMatcher.expectValue(PaneTitle, "All apps"))
            .assertCountEquals(if (isOpen) 1 else 0)
    }

    private fun chooseItAsTheHomeApp() = ShadowRoleManager.addRoleHolder(
        RoleManager.ROLE_HOME,
        application.packageName,
        Process.myUserHandle(),
    )

    private fun chooseAnotherHomeApp() = ShadowRoleManager.removeRoleHolder(
        RoleManager.ROLE_HOME,
        application.packageName,
        Process.myUserHandle(),
    )

    /** Goes back once, and says whether that closes the activity. */
    private fun ActivityScenario<MainActivity>.backCloses(): Boolean {
        composeRule.waitForIdle()
        var closes = false
        onActivity {
            it.onBackPressedDispatcher.onBackPressed()
            closes = it.isFinishing
        }
        return closes
    }
}
