package io.github.ivandietta.tengwarminimal

import android.app.Application
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.shadows.ShadowRoleManager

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
