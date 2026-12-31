package io.github.ivandietta.tengwarminimal.home

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ivandietta.tengwarminimal.R
import io.github.ivandietta.tengwarminimal.core.designsystem.icon.TengwarIcons
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.time.ClockTime
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** [HomeScreen] with its state from [HomeViewModel]. */
@Composable
fun HomeRoute(
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onSwipeUp = {
            viewModel.onSwipeUp()
            onOpenAllApps()
        },
        onOpenAllApps = onOpenAllApps,
        modifier = modifier,
    )
}

/**
 * The launcher's main page (design spec, section 4.1). For now it shows the clock, the date and the
 * hint at the swipe up. [onSwipeUp] is that gesture, and [onOpenAllApps] the other ways to the same
 * screen: a tap on the hint, and TalkBack's action.
 */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSwipeUp: () -> Unit,
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // A swipe up from the bottom edge is Android's own Home gesture, so Home's starts above it.
    val insets = WindowInsets.safeDrawing
        .union(WindowInsets.mandatorySystemGestures.only(WindowInsetsSides.Bottom))
    val swipeUp = rememberSwipeUpState(onSwipeUp)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TengwarMinimalTheme.colors.background)
            .windowInsetsPadding(insets)
            .draggable(
                state = swipeUp.draggableState,
                orientation = Orientation.Vertical,
                onDragStarted = { swipeUp.start() },
                onDragStopped = { velocity -> swipeUp.stop(velocity) },
            )
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        ClockAndDate(
            clockTime = uiState.clockTime,
            onOpenAllApps = onOpenAllApps,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        if (uiState.showSwipeUpHint) {
            GestureHint(
                text = stringResource(R.string.home_swipe_up_hint),
                arrow = TengwarIcons.arrowUp,
                onClick = onOpenAllApps,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

/**
 * The clock, which opens the alarms, and the date, which opens the calendar. They are the only
 * elements that Home always has, so they hold its TalkBack actions, such as [onOpenAllApps].
 */
@Composable
private fun ClockAndDate(
    clockTime: ClockTime,
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val homeActions = listOf(
        CustomAccessibilityAction(stringResource(R.string.all_apps_title)) {
            onOpenAllApps()
            true
        },
    )
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val spokenTime = clockTime.spokenTimeText(locale)
    val mutedColor = TengwarMinimalTheme.colors.muted
    Column(modifier = modifier) {
        Text(
            text = clockTime.timeText(locale),
            modifier = Modifier
                .clickable(onClickLabel = stringResource(R.string.home_open_alarms)) {
                    context.startActivitySafely(Intent(AlarmClock.ACTION_SHOW_ALARMS))
                }
                .semantics {
                    contentDescription = spokenTime
                    customActions = homeActions
                },
            color = TengwarMinimalTheme.colors.display,
            style = TengwarMinimalTheme.typography.clock,
        )
        Text(
            text = buildAnnotatedString {
                append(clockTime.weekdayText(locale))
                append(' ')
                withStyle(SpanStyle(color = mutedColor)) { append(clockTime.dateText(locale)) }
            },
            modifier = Modifier
                .clickable(onClickLabel = stringResource(R.string.home_open_calendar)) {
                    context.openCalendar(clockTime.dateTime.toInstant())
                }
                .semantics { customActions = homeActions },
            color = TengwarMinimalTheme.colors.onBackground,
            style = TengwarMinimalTheme.typography.date,
        )
    }
}

/**
 * Opens the calendar at [time], with the intent of the Calendar Provider guide, or else the main
 * screen of the calendar app.
 */
private fun Context.openCalendar(time: Instant) {
    val uri = CalendarContract.CONTENT_URI.buildUpon()
        .appendPath("time")
        .also { ContentUris.appendId(it, time.toEpochMilli()) }
        .build()
    if (!startActivitySafely(Intent(Intent.ACTION_VIEW, uri))) {
        startActivitySafely(
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR),
        )
    }
}

/**
 * Starts [intent] in a task of its own, as a launcher does, and tells whether it started. When no
 * app handles it, or the app refuses this one, nothing happens.
 */
private fun Context.startActivitySafely(intent: Intent): Boolean = try {
    startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    TengwarMinimalTheme {
        HomeScreen(
            uiState = HomeUiState(
                clockTime = ClockTime(
                    dateTime = ZonedDateTime.of(2026, 12, 1, 9, 41, 0, 0, ZoneOffset.UTC),
                    is24HourFormat = true,
                ),
                showSwipeUpHint = true,
            ),
            onSwipeUp = {},
            onOpenAllApps = {},
        )
    }
}
