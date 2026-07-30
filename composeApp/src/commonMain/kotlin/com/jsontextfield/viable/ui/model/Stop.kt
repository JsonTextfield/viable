package com.jsontextfield.viable.ui.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.parse
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

@Immutable
data class Stop(
    val code: String,
    val name: String? = null,
    val estimated: String? = null,
    val scheduled: String? = null,
    val eta: String? = null,
    val diff: String? = null,
    val diffMin: Int? = null,
    val arrival: Schedule? = null,
    val departure: Schedule? = null,
    val timeZone: String? = null,
) {
    val estimatedLocalTwelveHourTime: String?
        get() = getEstimatedTimeInstant()?.toLocalDateTime(TimeZone.of(timeZone ?: return null))?.format(twelveHourFormat)
    val estimatedLocalTwentyFourHourTime: String?
        get() = getEstimatedTimeInstant()?.toLocalDateTime(TimeZone.of(timeZone ?: return null))?.format(twentyFourHourFormat)
    val estimatedTwelveHourTime: String?
        get() = getEstimatedTimeInstant()?.toLocalDateTime(TimeZone.currentSystemDefault())?.format(twelveHourFormat)
    val estimatedTwentyFourHourTime: String?
        get() = getEstimatedTimeInstant()?.toLocalDateTime(TimeZone.currentSystemDefault())?.format(twentyFourHourFormat)

    private fun getEstimatedTimeInstant(): Instant? {
        return try {
            Instant.parse(estimated ?: return null, DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    companion object {
        private val frenchMonthNames = MonthNames(
            "janv.",
            "févr.",
            "mars",
            "avr.",
            "mai",
            "juin",
            "juil.",
            "août",
            "sept.",
            "oct.",
            "nov.",
            "déc."
        )
        private val twentyFourHourFormat: DateTimeFormat<LocalDateTime>
            get() = LocalDateTime.Format {
                day()
                char(' ')
                if (Locale.current.language.contains("fr")) {
                    monthName(frenchMonthNames)
                } else {
                    monthName(MonthNames.ENGLISH_ABBREVIATED)
                }
                chars(", ")
                hour()
                char(':')
                minute()
            }
        private val twelveHourFormat: DateTimeFormat<LocalDateTime>
            get() = LocalDateTime.Format {
                day()
                char(' ')
                if (Locale.current.language.contains("fr")) {
                    monthName(frenchMonthNames)
                } else {
                    monthName(MonthNames.ENGLISH_ABBREVIATED)
                }
                chars(", ")
                amPmHour(Padding.NONE)
                char(':')
                minute()
                char(' ')
                amPmMarker("a.m.", "p.m.")
            }
    }
}
