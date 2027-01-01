package io.github.ivandietta.tengwarminimal.core.platform.time

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.TestCoroutineScheduler

/**
 * A [DeviceClock] for tests. Its time starts at [start] and moves with the virtual time of
 * [scheduler], so `advanceTimeBy` in a test moves it too. The `set` functions change it as the
 * user would, and report the change through [changes].
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FakeDeviceClock(
    private val scheduler: TestCoroutineScheduler,
    start: Instant,
    private var zone: ZoneId = ZoneOffset.UTC,
    private var is24HourFormat: Boolean = true,
) : DeviceClock {
    private var offsetMillis = start.toEpochMilli() - scheduler.currentTime
    private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override fun now(): Instant = Instant.ofEpochMilli(scheduler.currentTime + offsetMillis)

    override fun zone(): ZoneId = zone

    override fun is24HourFormat(): Boolean = is24HourFormat

    override val changes: Flow<Unit> = _changes

    /** Sets the clock to [time], as the user or the network would. */
    fun setTime(time: Instant) {
        offsetMillis = time.toEpochMilli() - scheduler.currentTime
        _changes.tryEmit(Unit)
    }

    /**
     * Moves the time on by [duration] as when the device sleeps: what waits on [scheduler] doesn't
     * count that time, and nothing announces it.
     */
    fun sleep(duration: Duration) {
        offsetMillis += duration.toMillis()
    }

    /** Moves the device to [zone]. */
    fun setZone(zone: ZoneId) {
        this.zone = zone
        _changes.tryEmit(Unit)
    }

    /** Turns the 24-hour format on or off. */
    fun set24HourFormat(on: Boolean) {
        is24HourFormat = on
        _changes.tryEmit(Unit)
    }
}
