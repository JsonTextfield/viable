package com.jsontextfield.viable.ui.components

import com.jsontextfield.viable.ui.model.Alert
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.Train
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StopsListTest {

    private val stops = listOf(
        Stop(code = "OTTW", name = "Ottawa"),
        Stop(code = "KNGN", name = "Kingston"),
        Stop(code = "TRTO", name = "Toronto"),
    )

    @Test
    fun returnsNullWhenStationCodeNotInStops() {
        val train = Train(number = "45", times = stops)
        assertNull(
            stopListItemIndex(
                selectedTrain = train,
                alerts = emptyList(),
                stops = stops,
                stationCode = "MTRL",
            )
        )
    }

    @Test
    fun accountsForJourneySummaryAndStopsHeaderWithoutAlerts() {
        val train = Train(number = "45", times = stops)
        // [0] journey_summary, [1] stops_header, [2] OTTW, [3] KNGN, [4] TRTO
        assertEquals(2, stopListItemIndex(train, emptyList(), stops, "OTTW"))
        assertEquals(3, stopListItemIndex(train, emptyList(), stops, "KNGN"))
        assertEquals(4, stopListItemIndex(train, emptyList(), stops, "TRTO"))
    }

    @Test
    fun accountsForAlertsSection() {
        val alerts = listOf(Alert(), Alert())
        val train = Train(number = "45", times = stops, alerts = alerts)
        // [0] journey_summary, [1] alerts_header, [2] alert_0, [3] alert_1,
        // [4] alerts_spacer, [5] stops_header, [6] OTTW, [7] KNGN, [8] TRTO
        assertEquals(6, stopListItemIndex(train, alerts, stops, "OTTW"))
        assertEquals(8, stopListItemIndex(train, alerts, stops, "TRTO"))
    }

    @Test
    fun accountsForMissingJourneySummaryWhenNoSelectedTrain() {
        // [0] stops_header, [1] OTTW, [2] KNGN
        assertEquals(1, stopListItemIndex(null, emptyList(), stops, "OTTW"))
        assertEquals(2, stopListItemIndex(null, emptyList(), stops, "KNGN"))
    }
}
