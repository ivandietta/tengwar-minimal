package io.github.ivandietta.tengwarminimal.home

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.ivandietta.tengwarminimal.core.platform.time.ClockTime
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClockTextsTest {
    @Test
    fun timeText_24HourFormat_showsHoursAndMinutes() {
        val clockTime = clockTime("2026-12-01T21:05", is24HourFormat = true)

        assertEquals("21:05", clockTime.timeText(Locale.US))
    }

    @Test
    fun timeText_12HourFormat_leavesOutTheDayPeriod() {
        val clockTime = clockTime("2026-12-01T21:05", is24HourFormat = false)

        // The patterns are "h:mm a", "a h:mm" and "aK:mm".
        assertEquals("9:05", clockTime.timeText(Locale.US))
        assertEquals("9:05", clockTime.timeText(Locale.KOREA))
        assertEquals("9:05", clockTime.timeText(Locale.JAPAN))
    }

    @Test
    fun timeText_localeWithDigitsOfItsOwn_writesThem() {
        val clockTime = clockTime("2026-12-01T21:05", is24HourFormat = true)

        // Egyptian Arabic writes Arabic-Indic digits: ٢١:٠٥.
        assertEquals(
            "\u0662\u0661:\u0660\u0665",
            clockTime.timeText(Locale.forLanguageTag("ar-EG")),
        )
    }

    @Test
    fun spokenTimeText_12HourFormat_saysTheDayPeriod() {
        val clockTime = clockTime("2026-12-01T21:05", is24HourFormat = false)

        // CLDR puts a narrow no-break space before the day period.
        assertEquals("9:05 PM", clockTime.spokenTimeText(Locale.US).replace('\u202F', ' '))
    }

    @Test
    fun weekdayAndDate_followTheLocale() {
        val clockTime = clockTime("2026-12-01T09:41", is24HourFormat = true)
        val spanish = Locale.forLanguageTag("es-ES")

        assertEquals("Tuesday", clockTime.weekdayText(Locale.US))
        assertEquals("December 1", clockTime.dateText(Locale.US))
        assertEquals("1 December", clockTime.dateText(Locale.UK))
        assertEquals("martes", clockTime.weekdayText(spanish))
        assertEquals("1 de diciembre", clockTime.dateText(spanish))
    }

    @Test
    fun dateText_zoneFarFromUtc_showsTheLocalDate() {
        // At 09:41 on 1 December in Kiritimati, UTC+14, it is still 30 November in UTC.
        val dateTime =
            LocalDateTime.parse("2026-12-01T09:41").atZone(ZoneId.of("Pacific/Kiritimati"))
        val clockTime = ClockTime(dateTime, is24HourFormat = true)

        assertEquals("09:41", clockTime.timeText(Locale.US))
        assertEquals("Tuesday", clockTime.weekdayText(Locale.US))
        assertEquals("December 1", clockTime.dateText(Locale.US))
    }

    @Test
    fun withoutDayPeriod_dayPeriodAtEitherEnd_removesItAndItsSpace() {
        assertEquals("h:mm", withoutDayPeriod("h:mm a"))
        assertEquals("h:mm", withoutDayPeriod("h:mm\u202Fa"))
        assertEquals("h:mm", withoutDayPeriod("a h:mm"))
        assertEquals("h:mm", withoutDayPeriod("Bh:mm"))
    }

    @Test
    fun withoutDayPeriod_quotedText_keepsIt() {
        assertEquals("'l''aube' h:mm", withoutDayPeriod("'l''aube' h:mm a"))
    }

    private fun clockTime(localDateTime: String, is24HourFormat: Boolean) =
        ClockTime(LocalDateTime.parse(localDateTime).atZone(ZoneOffset.UTC), is24HourFormat)
}
