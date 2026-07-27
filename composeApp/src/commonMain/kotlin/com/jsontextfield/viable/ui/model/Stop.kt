package com.jsontextfield.viable.ui.model

import androidx.compose.runtime.Immutable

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
)
