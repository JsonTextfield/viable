package com.jsontextfield.viable.ui.model

import org.jetbrains.compose.resources.StringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.time_format_12_hour
import viable.composeapp.generated.resources.time_format_24_hour
import viable.composeapp.generated.resources.time_format_relative

enum class TimeFormat(val key: StringResource) {
    RELATIVE(Res.string.time_format_relative),
    TWENTY_FOUR_HOUR(Res.string.time_format_24_hour),
    TWELVE_HOUR(Res.string.time_format_12_hour),
}