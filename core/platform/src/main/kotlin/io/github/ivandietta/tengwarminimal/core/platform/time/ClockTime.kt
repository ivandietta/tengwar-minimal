package io.github.ivandietta.tengwarminimal.core.platform.time

import java.time.Duration
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart

/** What a clock shows: the date and time in the device's time zone, and the time format. */
data class ClockTime(val dateTime: ZonedDateTime, val is24HourFormat: Boolean)

/** The time this clock shows now. */
fun DeviceClock.currentTime(): ClockTime =
    ClockTime(dateTime = now().atZone(zone()), is24HourFormat = is24HourFormat())

/**
 * The time this clock shows: now, then at the start of every minute, and again whenever the time,
 * the time zone or the 24-hour setting changes. A change starts the count to the next minute again
 * from the new time, as Android's `TextClock` does.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun DeviceClock.clockTimes(): Flow<ClockTime> = changes
    .onStart { emit(Unit) }
    .flatMapLatest { minuteTicks() }

private fun DeviceClock.minuteTicks(): Flow<ClockTime> = flow {
    while (true) {
        emit(currentTime())
        delay(millisUntilNextMinute(now().atZone(zone())))
    }
}

/** The time from [now] to the start of the next minute, rounded up to a whole millisecond. */
private fun millisUntilNextMinute(now: ZonedDateTime): Long {
    val nextMinute = now.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
    val nanos = Duration.between(now, nextMinute).toNanos()
    return (nanos + NANOS_PER_MILLI - 1) / NANOS_PER_MILLI
}

private const val NANOS_PER_MILLI = 1_000_000L
