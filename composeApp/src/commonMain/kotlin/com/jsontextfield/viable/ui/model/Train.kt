package com.jsontextfield.viable.ui.model

import com.jsontextfield.viable.toMixedCase

data class Train(
    val number: String? = null,
    val departed: Boolean? = null,
    val arrived: Boolean? = null,
    val from: String? = null,
    val to: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val times: List<Stop>? = null,
    val alerts: List<Alert>? = null,
){
    val routeNumber: String = number?.split(' ')?.firstOrNull().orEmpty()
    val name: String = "${number.orEmpty()} ${from.orEmpty()} -> ${to.orEmpty()}".toMixedCase()
    val nextStop: Stop? = times?.firstOrNull { it.eta != "ARR" }
    val hasLocation: Boolean = lat != null && lng != null
    val isEnabled: Boolean = hasLocation && nextStop != null
}
