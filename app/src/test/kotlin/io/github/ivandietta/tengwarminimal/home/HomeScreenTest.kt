package io.github.ivandietta.tengwarminimal.home

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.provider.AlarmClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.time.ClockTime
import io.github.ivandietta.tengwarminimal.core.platform.time.FakeDeviceClock
import io.github.ivandietta.tengwarminimal.data.CoreData
import io.github.ivandietta.tengwarminimal.data.CoreDataRepository
import io.github.ivandietta.tengwarminimal.data.FakeDataStore
import io.github.ivandietta.tengwarminimal.keyboardOverride
import io.github.ivandietta.tengwarminimal.textLayoutResult
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS")
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val application: Application = ApplicationProvider.getApplicationContext()
    private var swipesUp = 0
    private var otherWaysToAllApps = 0

    @Test
    fun clock_24HourFormat_showsHoursAndMinutes() {
        showHome(at = "2026-12-01T09:41", is24HourFormat = true)

        composeRule.onNodeWithText("09:41").assertIsDisplayed()
    }

    @Test
    fun clock_homeShownAgain_neverShowsTheOldTime() {
        val clock = FakeDeviceClock(TestCoroutineScheduler(), Instant.parse("2026-12-01T09:41:00Z"))
        val viewModel = HomeViewModel(clock, CoreDataRepository(FakeDataStore(CoreData())))
        var isHomeShown by mutableStateOf(true)
        composeRule.setContent {
            TengwarMinimalTheme {
                if (isHomeShown) HomeRoute(onOpenAllApps = {}, viewModel = viewModel)
            }
        }
        composeRule.onNodeWithText("09:41").assertIsDisplayed()
        composeRule.runOnIdle { isHomeShown = false }
        composeRule.onNodeWithText("09:41").assertDoesNotExist()
        clock.sleep(Duration.ofHours(1))

        // Frame by frame, since Home draws the first one before it collects its state.
        composeRule.mainClock.autoAdvance = false
        composeRule.runOnIdle { isHomeShown = true }
        repeat(5) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.onNodeWithText("09:41").assertDoesNotExist()
        }
        composeRule.onNodeWithText("10:41").assertExists()
    }

    @Test
    fun clock_12HourFormat_showsTheTimeAndSaysTheDayPeriod() {
        showHome(at = "2026-12-01T21:05", is24HourFormat = false)

        composeRule.onNodeWithText("9:05")
            .assertIsDisplayed()
            .assertContentDescriptionContains("PM", substring = true)
    }

    @Test
    @Config(qualifiers = "+w320dp-h640dp", fontScale = 2f)
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun clock_largestFontOnTheNarrowestScreen_staysOnOneLine() {
        // 200% is the largest font size, and the largest display size leaves a phone at least
        // 320 dp wide. 04:44 is the widest time in Inter. Text is measured for real only in
        // Robolectric's native graphics.
        showHome(at = "2026-12-01T04:44")

        assertEquals(1, composeRule.onNodeWithText("04:44").textLayoutResult().lineCount)
    }

    @Test
    fun date_showsTheWeekdayAndTheDate() {
        showHome(at = "2026-12-01T09:41")

        composeRule.onNodeWithText("Tuesday December 1").assertIsDisplayed()
    }

    @Test
    fun date_touchTarget_isAtLeast48Dp() {
        showHome(at = "2026-12-01T09:41")

        val date = composeRule.onNodeWithText("Tuesday December 1").fetchSemanticsNode()
        val height = with(composeRule.density) { date.touchBoundsInRoot.height.toDp() }
        assertTrue("The date's touch target is $height tall", height >= 48.dp)
    }

    @Test
    fun clock_tap_opensTheAlarms() {
        showHome(at = "2026-12-01T09:41")

        composeRule.onNodeWithText("09:41").performClick()

        val intent = shadowOf(application).nextStartedActivity
        assertEquals(AlarmClock.ACTION_SHOW_ALARMS, intent.action)
        assertNotEquals(0, intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    @Test
    fun date_tap_opensTheCalendarAtThatTime() {
        showHome(at = "2026-12-01T09:41")

        composeRule.onNodeWithText("Tuesday December 1").performClick()

        val intent = shadowOf(application).nextStartedActivity
        val millis = Instant.parse("2026-12-01T09:41:00Z").toEpochMilli()
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("content://com.android.calendar/time/$millis", intent.dataString)
        assertNotEquals(0, intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    @Test
    fun date_tapWithNoCalendarForATime_opensTheCalendarApp() {
        // Robolectric starts only the intents that an app handles. This calendar app has a main
        // screen and doesn't open at a time. Robolectric matches an intent by its own action and
        // categories, not by its selector as Android does, so the app takes the main intent's.
        shadowOf(application).checkActivities(true)
        val calendarApp = ComponentName("org.example.calendar", "org.example.calendar.MainActivity")
        shadowOf(application.packageManager).apply {
            addActivityIfNotPresent(calendarApp)
            addIntentFilterForActivity(
                calendarApp,
                IntentFilter(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_DEFAULT)
                    addCategory(Intent.CATEGORY_LAUNCHER)
                },
            )
        }
        showHome(at = "2026-12-01T09:41")

        composeRule.onNodeWithText("Tuesday December 1").performClick()

        val intent = shadowOf(application).nextStartedActivity
        assertEquals(Intent.ACTION_MAIN, intent.action)
        assertTrue(intent.selector!!.hasCategory(Intent.CATEGORY_APP_CALENDAR))
    }

    @Test
    fun swipeUp_flick_opensAllAppsOnce() {
        showHome()

        composeRule.onRoot().performTouchInput { swipeUp() }

        assertEquals(1, swipesUp)
        assertEquals(0, otherWaysToAllApps)
    }

    @Test
    fun swipeUp_startedOnTheHint_opensAllApps() {
        showHome(showSwipeUpHint = true)

        composeRule.onNodeWithText("Swipe up for apps")
            .performTouchInput { swipeUp(endY = -200.dp.toPx()) }

        assertEquals(1, swipesUp)
        assertEquals(0, otherWaysToAllApps)
    }

    @Test
    fun swipeUp_cancelled_doesNotOpenAllApps() {
        showHome()

        composeRule.onRoot().performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(0f, -20.dp.toPx())) }
            cancel()
        }

        assertEquals(0, swipesUp)
    }

    @Test
    fun swipeUp_fingerStopsSoonAndThenLifts_doesNotOpenAllApps() {
        showHome()

        composeRule.onRoot().performTouchInput {
            down(center)
            repeat(2) { moveBy(Offset(0f, -20.dp.toPx())) }
            advanceEventTime(500)
            up()
        }

        assertEquals(0, swipesUp)
    }

    @Test
    fun swipeUp_twoShortSlowDrags_doNotAddUp() {
        showHome()

        repeat(2) {
            composeRule.onRoot().performTouchInput {
                swipeUp(startY = centerY, endY = centerY - 50.dp.toPx(), durationMillis = 2_000)
            }
        }

        assertEquals(0, swipesUp)
    }

    @Test
    fun swipe_downOrToTheSide_doesNotOpenAllApps() {
        showHome()

        composeRule.onRoot().performTouchInput {
            swipeDown()
            swipeLeft()
            swipeRight()
        }

        assertEquals(0, swipesUp)
    }

    @Test
    fun hint_shown_opensAllAppsWithATap() {
        showHome(showSwipeUpHint = true)

        composeRule.onNodeWithText("Swipe up for apps")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertEquals(1, otherWaysToAllApps)
        assertEquals(0, swipesUp)
    }

    @Test
    fun hint_keyboardOfAllAppsStillClosing_staysInItsPlace() {
        var keyboard by mutableStateOf(0.dp)
        composeRule.setContent {
            DeviceConfigurationOverride(keyboardOverride(keyboard)) {
                Home(at = "2026-12-01T09:41", showSwipeUpHint = true)
            }
        }
        val hint = composeRule.onNodeWithText("Swipe up for apps")
        val place = hint.getUnclippedBoundsInRoot()

        keyboard = 300.dp

        assertEquals(place, hint.getUnclippedBoundsInRoot())
    }

    @Test
    fun hint_gestureAlreadyUsed_isNotShown() {
        showHome(showSwipeUpHint = false)

        composeRule.onNodeWithText("Swipe up for apps").assertDoesNotExist()
    }

    @Test
    @OptIn(ExperimentalTestApi::class)
    fun talkBackAction_onTheClockAndTheDate_opensAllApps() {
        showHome(at = "2026-12-01T09:41")

        listOf("09:41", "Tuesday December 1").forEach {
            composeRule.onNodeWithText(it).performCustomAccessibilityActionWithLabel("All apps")
        }

        assertEquals(2, otherWaysToAllApps)
    }

    private fun showHome(
        at: String = "2026-12-01T09:41",
        is24HourFormat: Boolean = true,
        showSwipeUpHint: Boolean = false,
    ) {
        composeRule.setContent { Home(at, is24HourFormat, showSwipeUpHint) }
    }

    @Composable
    private fun Home(at: String, is24HourFormat: Boolean = true, showSwipeUpHint: Boolean = false) {
        val clockTime = ClockTime(LocalDateTime.parse(at).atZone(ZoneOffset.UTC), is24HourFormat)
        TengwarMinimalTheme {
            HomeScreen(
                uiState = HomeUiState(clockTime, showSwipeUpHint),
                onSwipeUp = { swipesUp++ },
                onOpenAllApps = { otherWaysToAllApps++ },
            )
        }
    }
}
