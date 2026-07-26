package com.jsontextfield.viable.ui.model

data class Stop(
    val name: String? = null,
    val code: String? = null,
    val estimated: String? = null,
    val scheduled: String? = null,
    val eta: String? = null,
    val diff: String? = null,
    val diffMin: Int? = null,
    val arrival: Schedule? = null,
    val departure: Schedule? = null,
)
