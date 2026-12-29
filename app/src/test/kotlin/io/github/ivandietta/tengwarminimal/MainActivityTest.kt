package io.github.ivandietta.tengwarminimal

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.android.controller.ActivityController

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val application: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun homeIntent_resolvesToTheActivity() {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)

        val resolved = application.packageManager
            .resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)

        assertEquals(MainActivity::class.java.name, resolved?.activityInfo?.name)
    }

    @Test
    fun back_asTheHomeApp_staysOnHome() {
        open(intentWith(Intent.CATEGORY_HOME)).use { assertFalse(it.backCloses()) }
    }

    @Test
    fun back_asTheHomeAppReopenedFromItsIcon_staysOnHome() {
        open(intentWith(Intent.CATEGORY_HOME)).use { home ->
            home.newIntent(intentWith(Intent.CATEGORY_LAUNCHER))
            composeRule.waitForIdle()

            assertFalse(home.backCloses())
            // Android recreates an activity, such as for a new theme, with the intent it holds.
            open(home.get().intent).use { assertFalse(it.backCloses()) }
        }
    }

    @Test
    fun back_openedFromItsIcon_leavesTheApp() {
        open(intentWith(Intent.CATEGORY_LAUNCHER)).use { assertTrue(it.backCloses()) }
    }

    private fun intentWith(category: String): Intent = Intent(Intent.ACTION_MAIN)
        .addCategory(category)
        .setClass(application, MainActivity::class.java)

    // Not ActivityScenario, which waits forever for an activity whose intent changes.
    private fun open(intent: Intent): ActivityController<MainActivity> =
        Robolectric.buildActivity(MainActivity::class.java, intent).setup()

    /** Goes back once, and says whether that closes the activity. */
    private fun ActivityController<MainActivity>.backCloses(): Boolean {
        get().onBackPressedDispatcher.onBackPressed()
        return get().isFinishing
    }
}
