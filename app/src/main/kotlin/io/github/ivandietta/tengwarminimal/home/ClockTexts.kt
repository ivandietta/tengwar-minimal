package io.github.ivandietta.tengwarminimal.home

import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import android.text.format.DateFormat
import io.github.ivandietta.tengwarminimal.core.platform.time.ClockTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.Date
import java.util.Locale

/**
 * The clock's text: hours and minutes in the device's format. In the 12-hour format it leaves out
 * the day period (AM or PM), as the status bar does.
 */
internal fun ClockTime.timeText(locale: Locale): String =
    dateTime.formatWithIcu(withoutDayPeriod(timePattern(locale)), locale)

/** The clock as TalkBack reads it: the whole time, with AM or PM in the 12-hour format. */
internal fun ClockTime.spokenTimeText(locale: Locale): String =
    dateTime.formatWithIcu(timePattern(locale), locale)

/** The day of the week, such as "Tuesday". */
internal fun ClockTime.weekdayText(locale: Locale): String =
    dateTime.formatWithIcu(WEEKDAY_PATTERN, locale)

/** The month and the day in the order of [locale], such as "December 1" in US English. */
internal fun ClockTime.dateText(locale: Locale): String =
    dateTime.formatWithIcu(DateFormat.getBestDateTimePattern(locale, DATE_SKELETON), locale)

private fun ClockTime.timePattern(locale: Locale): String = DateFormat.getBestDateTimePattern(
    locale,
    if (is24HourFormat) HOURS_24_SKELETON else HOURS_12_SKELETON,
)

/**
 * [pattern] without its day period: the pattern letters `a`, `b` and `B` outside quotes, and the
 * spaces this leaves at either end. CLDR puts the day period at the start or at the end of the time.
 */
internal fun withoutDayPeriod(pattern: String): String {
    var quoted = false
    val kept = StringBuilder()
    for (char in pattern) {
        if (char == '\'') quoted = !quoted
        if (quoted || char !in DAY_PERIOD_LETTERS) kept.append(char)
    }
    return kept.trim().toString()
}

/**
 * Formats this date and time with ICU, which made the [pattern], so the pattern reads as ICU meant
 * it and the digits are the locale's own, such as the Arabic-Indic digits of Egyptian Arabic:
 * java.time writes ASCII digits unless told otherwise. java.time has already worked out the date
 * and time in their zone, so ICU formats them as they are, on a clock with no offset.
 */
private fun ZonedDateTime.formatWithIcu(pattern: String, locale: Locale): String {
    val formatter = SimpleDateFormat(pattern, locale)
    formatter.timeZone = TimeZone.GMT_ZONE
    return formatter.format(Date(toLocalDateTime().toInstant(ZoneOffset.UTC).toEpochMilli()))
}

private const val HOURS_24_SKELETON = "Hm"
private const val HOURS_12_SKELETON = "hm"
private const val WEEKDAY_PATTERN = "EEEE"
private const val DATE_SKELETON = "MMMMd"
private const val DAY_PERIOD_LETTERS = "abB"
