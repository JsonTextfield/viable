package com.jsontextfield.viable.ui.model

import androidx.compose.runtime.Immutable

@Immutable
data class Alert(
    val header: LocalizedString? = null,
    val description: LocalizedString? = null,
    val url: LocalizedString? = null,
)
