package io.github.ivandietta.tengwarminimal.home

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ivandietta.tengwarminimal.R
import io.github.ivandietta.tengwarminimal.core.designsystem.theme.TengwarMinimalTheme
import io.github.ivandietta.tengwarminimal.core.platform.time.ClockTime
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** [HomeScreen] with its state from [HomeViewModel]. */
@Composable
fun HomeRoute(modifier: Modifier = Modifier, viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(uiState = uiState, modifier = modifier)
}

/** The launcher's main page (design spec, section 4.1). For now it shows the clock and the date. */
@Composable
fun HomeScreen(uiState: HomeUiState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TengwarMinimalTheme.colors.background)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp),
    ) {
        ClockAndDate(
            clockTime = uiState.clockTime,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

/** The clock, which opens the alarms, and the date, which opens the calendar. */
@Composable
private fun ClockAndDate(clockTime: ClockTime, modifier: Modifier = Modifier) {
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
                .semantics { contentDescription = spokenTime },
            color = TengwarMinimalTheme.colors.display,
            style = TengwarMinimalTheme.typography.clock,
        )
        Text(
            text = buildAnnotatedString {
                append(clockTime.weekdayText(locale))
                append(' ')
                withStyle(SpanStyle(color = mutedColor)) { append(clockTime.dateText(locale)) }
            },
            modifier = Modifier.clickable(
                onClickLabel = stringResource(R.string.home_open_calendar),
            ) {
                context.openCalendar(clockTime.dateTime.toInstant())
            },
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
            ),
        )
    }
}
