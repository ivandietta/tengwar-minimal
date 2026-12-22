package io.github.ivandietta.tengwarminimal.core.platform.time

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClockTimesTest {
    @Test
    fun clockTimes_collected_emitsTheCurrentTimeFirst() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-21T09:41:30Z"))

        val times = collectClockTimes(clock)

        assertEquals(listOf(LocalDateTime.parse("2026-12-21T09:41:30")), times.localTimes())
        assertEquals(true, times.single().is24HourFormat)
    }

    @Test
    fun clockTimes_minuteEnds_emitsAtTheStartOfEachMinute() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-21T09:41:30Z"))
        val times = collectClockTimes(clock)

        advanceTimeBy(29_999)
        runCurrent()
        assertEquals(1, times.size)
        advanceTimeBy(1)
        runCurrent()
        advanceTimeBy(60_000)
        runCurrent()

        assertEquals(
            listOf(
                LocalDateTime.parse("2026-12-21T09:41:30"),
                LocalDateTime.parse("2026-12-21T09:42:00"),
                LocalDateTime.parse("2026-12-21T09:43:00"),
            ),
            times.localTimes(),
        )
    }

    @Test
    fun clockTimes_zoneChanges_emitsTheTimeInTheNewZone() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-21T09:41:30Z"))
        val times = collectClockTimes(clock)

        clock.setZone(ZoneId.of("Asia/Tokyo"))
        runCurrent()

        assertEquals(
            LocalDateTime.parse("2026-12-21T18:41:30"),
            times.last().dateTime.toLocalDateTime(),
        )
        assertEquals(ZoneId.of("Asia/Tokyo"), times.last().dateTime.zone)
    }

    @Test
    fun clockTimes_24HourSettingChanges_emitsTheNewFormat() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-21T09:41:30Z"))
        val times = collectClockTimes(clock)

        clock.set24HourFormat(on = false)
        runCurrent()

        assertEquals(2, times.size)
        assertFalse(times.last().is24HourFormat)
    }

    @Test
    fun clockTimes_timeSet_countsTheNextMinuteFromTheNewTime() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-21T09:41:30Z"))
        val times = collectClockTimes(clock)

        clock.setTime(Instant.parse("2026-12-21T10:00:45Z"))
        runCurrent()
        advanceTimeBy(14_999)
        runCurrent()
        assertEquals(2, times.size)
        advanceTimeBy(1)
        runCurrent()

        assertEquals(
            listOf(
                LocalDateTime.parse("2026-12-21T09:41:30"),
                LocalDateTime.parse("2026-12-21T10:00:45"),
                LocalDateTime.parse("2026-12-21T10:01:00"),
            ),
            times.localTimes(),
        )
    }

    @Test
    fun clockTimes_midnightPasses_emitsTheNextDay() = runTest {
        val clock = FakeDeviceClock(testScheduler, Instant.parse("2026-12-21T23:59:30Z"))
        val times = collectClockTimes(clock)

        advanceTimeBy(30_000)
        runCurrent()

        assertEquals(
            LocalDateTime.parse("2026-12-22T00:00:00"),
            times.last().dateTime.toLocalDateTime(),
        )
    }

    @Test
    fun clockTimes_daylightSavingTimeStarts_skipsTheMissingHour() = runTest {
        // In New York, clocks go from 01:59 straight to 03:00 on 14 March 2027.
        val clock = FakeDeviceClock(
            testScheduler,
            Instant.parse("2027-03-14T06:59:30Z"),
            zone = ZoneId.of("America/New_York"),
        )
        val times = collectClockTimes(clock)

        advanceTimeBy(30_000)
        runCurrent()

        assertEquals(
            listOf(
                LocalDateTime.parse("2027-03-14T01:59:30"),
                LocalDateTime.parse("2027-03-14T03:00:00"),
            ),
            times.localTimes(),
        )
    }

    /** Collects [clock]'s [clockTimes] until the test ends, and returns what it has collected. */
    private fun TestScope.collectClockTimes(clock: DeviceClock): List<ClockTime> {
        val times = mutableListOf<ClockTime>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            clock.clockTimes().collect { times += it }
        }
        return times
    }

    private fun List<ClockTime>.localTimes(): List<LocalDateTime> =
        map { it.dateTime.toLocalDateTime() }
}
