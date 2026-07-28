package com.jsontextfield.viable.ui.model

import org.jetbrains.compose.resources.StringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.theme_mode_dark
import viable.composeapp.generated.resources.theme_mode_default
import viable.composeapp.generated.resources.theme_mode_light

enum class ThemeMode(val key: StringResource) {
    LIGHT(Res.string.theme_mode_light),
    DARK(Res.string.theme_mode_dark),
    DEFAULT(Res.string.theme_mode_default)
}