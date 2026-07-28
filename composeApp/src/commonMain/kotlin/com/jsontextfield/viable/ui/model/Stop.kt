package com.jsontextfield.viable.ui.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.MonthNames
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
    fun getEstimatedLocalTime(timeFormat: TimeFormat): String? {
        if (estimated == null || timeZone == null) return null
        try {
            val localDateTime = Instant
                .parse(estimated, DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET)
                .toLocalDateTime(TimeZone.of(timeZone))
            if (timeFormat == TimeFormat.TWENTY_FOUR_HOUR) {
                return localDateTime.format(
                    LocalDateTime.Format {
                        day()
                        char(' ')
                        monthName(MonthNames.ENGLISH_ABBREVIATED)
                        chars(", ")
                        hour()
                        char(':')
                        minute()
                    }
                )
            } else {
                return localDateTime
                    .format(
                        LocalDateTime.Format {
                            day()
                            char(' ')
                            monthName(MonthNames.ENGLISH_ABBREVIATED)
                            chars(", ")
                            amPmHour()
                            char(':')
                            minute()
                            char(' ')
                            amPmMarker("AM", "PM")
                        }
                    )
            }
        } catch (_: IllegalArgumentException) {
        }
        return null
    }
    fun getEstimatedTime(timeFormat: TimeFormat): String? {
        if (estimated == null || timeFormat == TimeFormat.RELATIVE) {
            return eta
        }
        try {
            val localDateTime = Instant
                .parse(estimated, DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET)
                .toLocalDateTime(TimeZone.currentSystemDefault())
            if (timeFormat == TimeFormat.TWENTY_FOUR_HOUR) {
                return localDateTime.format(
                    LocalDateTime.Format {
                        day()
                        char(' ')
                        monthName(MonthNames.ENGLISH_ABBREVIATED)
                        chars(", ")
                        hour()
                        char(':')
                        minute()
                    }
                )
            } else {
                return localDateTime
                    .format(
                        LocalDateTime.Format {
                            day()
                            char(' ')
                            monthName(MonthNames.ENGLISH_ABBREVIATED)
                            chars(", ")
                            amPmHour()
                            char(':')
                            minute()
                            char(' ')
                            amPmMarker("AM", "PM")
                        }
                    )
            }
        } catch (_: IllegalArgumentException) {
        }
        return estimated
    }
}
