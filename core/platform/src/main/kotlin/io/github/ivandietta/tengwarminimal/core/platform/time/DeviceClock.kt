package io.github.ivandietta.tengwarminimal.core.platform.time

import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow

/**
 * The device's clock, its time zone and its time format. Logic reads the time here, never from
 * the system, so that it runs in JVM tests with a fake clock (brief, section 5). [clockTimes] turns
 * it into the time a clock shows.
 */
interface DeviceClock {
    /** The current instant. */
    fun now(): Instant

    /** The device's time zone. */
    fun zone(): ZoneId

    /** Whether the device shows times in the 24-hour format. */
    fun is24HourFormat(): Boolean

    /**
     * Emits whenever the time is set, or the time zone or the 24-hour setting changes, while it is
     * collected. The new values come from [now], [zone] and [is24HourFormat].
     */
    val changes: Flow<Unit>
}
