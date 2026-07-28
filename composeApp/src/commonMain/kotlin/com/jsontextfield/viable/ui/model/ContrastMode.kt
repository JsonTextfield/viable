package com.jsontextfield.viable.ui.model

import org.jetbrains.compose.resources.StringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.contrast_mode_high
import viable.composeapp.generated.resources.contrast_mode_medium
import viable.composeapp.generated.resources.contrast_mode_normal

enum class ContrastMode(val key: StringResource) {
    NORMAL(Res.string.contrast_mode_normal),
    MEDIUM(Res.string.contrast_mode_medium),
    HIGH(Res.string.contrast_mode_high),
}