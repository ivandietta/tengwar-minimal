package io.github.ivandietta.tengwarminimal.home

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.provider.AlarmClock
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.time.ClockTime
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS")
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val application: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun clock_24HourFormat_showsHoursAndMinutes() {
        showHome(at = "2026-12-01T09:41", is24HourFormat = true)

        composeRule.onNodeWithText("09:41").assertIsDisplayed()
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

    private fun showHome(at: String, is24HourFormat: Boolean = true) {
        val clockTime = ClockTime(LocalDateTime.parse(at).atZone(ZoneOffset.UTC), is24HourFormat)
        composeRule.setContent {
            TengwarMinimalTheme {
                HomeScreen(uiState = HomeUiState(clockTime))
            }
        }
    }

    private fun SemanticsNodeInteraction.textLayoutResult(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val getTextLayoutResult = fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult]
        assertTrue(getTextLayoutResult.action?.invoke(results) == true)
        return results.single()
    }
}
