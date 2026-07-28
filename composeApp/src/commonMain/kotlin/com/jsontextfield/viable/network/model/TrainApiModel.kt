@file:OptIn(ExperimentalSerializationApi::class)

package com.jsontextfield.viable.network.model

import com.jsontextfield.viable.ui.model.Alert
import com.jsontextfield.viable.ui.model.LocalizedString
import com.jsontextfield.viable.ui.model.Schedule
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.Train
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class TrainApiModel(
    val number: String? = null,
    val from: String? = null,
    val to: String? = null,
    val departed: Boolean? = null,
    val arrived: Boolean? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val times: List<Time>? = null,
    val alerts: List<Alert>? = null,
    val instance: String? = null,
) {
    @Serializable
    data class Time(
        val code: String,
        val station: String? = null,
        val tz: String? = null,
        val estimated: String? = null,
        val scheduled: String? = null,
        val eta: String? = null,
        val arrival: StopEvent? = null,
        val departure: StopEvent? = null,
        val diff: String? = null,
        val diffMin: Int? = null,
    ) {
        @Serializable
        data class StopEvent(
            val estimated: String? = null,
            val scheduled: String? = null,
        )
    }

    @Serializable
    data class Alert(
        val header: TranslatedString? = null,
        val description: TranslatedString? = null,
        val url: TranslatedString? = null,
    ) {
        @Serializable
        data class TranslatedString(
            val en: String? = null,
            val fr: String? = null,
        )
    }
}

fun TrainApiModel.toUiModel(): Train {
    return Train(
        number = number,
        departed = departed,
        arrived = arrived,
        from = from,
        to = to,
        lat = lat,
        lng = lng,
        times = times?.map { it.toUiModel() },
        alerts = alerts?.map { it.toUiModel() },
    )
}

fun TrainApiModel.Time.toUiModel(): Stop {
    return Stop(
        code = code,
        name = station,
        estimated = estimated,
        scheduled = scheduled,
        eta = eta,
        diff = diff,
        diffMin = diffMin,
        arrival = arrival?.toUiModel(),
        departure = departure?.toUiModel(),
        timeZone = tz,
    )
}

fun TrainApiModel.Time.StopEvent.toUiModel(): Schedule {
    return Schedule(
        estimated = estimated,
        scheduled = scheduled,
    )
}

fun TrainApiModel.Alert.toUiModel(): Alert {
    return Alert(
        header = header?.toUiModel(),
        description = description?.toUiModel(),
        url = url?.toUiModel(),
    )
}

fun TrainApiModel.Alert.TranslatedString.toUiModel(): LocalizedString {
    return LocalizedString(
        en = en,
        fr = fr,
    )
}
