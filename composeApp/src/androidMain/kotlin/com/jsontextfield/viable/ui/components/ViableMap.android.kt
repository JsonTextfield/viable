package com.jsontextfield.viable.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.jsontextfield.viable.data.database.entities.Shape
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.Train
import org.apache.commons.text.StringEscapeUtils
import org.jetbrains.compose.resources.stringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.arrived
import viable.composeapp.generated.resources.departed
import viable.composeapp.generated.resources.next_stop

@Composable
actual fun ViableMap(
    modifier: Modifier,
    shouldMoveCamera: Boolean,
    selectedTrain: Train?,
    selectedStation: Station?,
    routeLine: List<Shape>,
    isPortrait: Boolean,
    theme: ThemeMode,
    onStationMarkerClick: (Station) -> Unit,
) {
    val cameraPositionState = rememberCameraPositionState()
    LaunchedEffect(selectedTrain) {
        if (selectedTrain?.lat != null && selectedTrain.lng != null && shouldMoveCamera) {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLng(
                    LatLng(selectedTrain.lat, selectedTrain.lng),
                ),
            )
        }
    }

    val isDarkMap = theme == ThemeMode.DARK || (theme == ThemeMode.DEFAULT && isSystemInDarkTheme())
    val mapColorScheme = if (isDarkMap) ComposeMapColorScheme.DARK else ComposeMapColorScheme.LIGHT
    val routeCasingColor = if (isDarkMap) {
        Color(0xFF0E1117).copy(alpha = 0.85f)
    } else {
        Color.White.copy(alpha = 0.9f)
    }
    val routePoints = routeLine.map { LatLng(it.lat, it.lon) }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        mapColorScheme = mapColorScheme,
        properties = MapProperties(
            minZoomPreference = 5f,
            maxZoomPreference = 15f,
            latLngBoundsForCameraTarget = if (routeLine.isNotEmpty()) {
                LatLngBounds.builder().run {
                    for (shape in routeLine) {
                        include(LatLng(shape.lat, shape.lon))
                    }
                    build()
                }
            } else {
                null
            },
        ),
        contentPadding = PaddingValues(
            bottom = if (isPortrait) 0.dp else WindowInsets.safeDrawing.asPaddingValues()
                .calculateBottomPadding(),
            end = WindowInsets.safeDrawing.asPaddingValues()
                .calculateEndPadding(LayoutDirection.Ltr),
        ),
    ) {
        selectedTrain?.let { train ->
            if (routePoints.isNotEmpty()) {
                Polyline(
                    endCap = RoundCap(),
                    startCap = RoundCap(),
                    jointType = JointType.ROUND,
                    points = routePoints,
                    color = routeCasingColor,
                    width = 16f,
                    zIndex = 0f,
                )
                Polyline(
                    endCap = RoundCap(),
                    startCap = RoundCap(),
                    jointType = JointType.ROUND,
                    points = routePoints,
                    color = MaterialTheme.colorScheme.primary,
                    width = 10f,
                    zIndex = 0.5f,
                )
            }
            if (train.lat != null && train.lng != null) {
                val trainMarkerState = rememberUpdatedMarkerState(
                    position = LatLng(train.lat, train.lng),
                )
                val snippet = when {
                    train.departed == false -> stringResource(Res.string.departed)
                    train.arrived == true -> stringResource(Res.string.arrived)
                    else -> stringResource(
                        Res.string.next_stop,
                        train.nextStop?.name ?: "",
                        StringEscapeUtils.unescapeHtml4(train.nextStop?.eta ?: ""),
                    )
                }
                MarkerComposable(
                    keys = arrayOf(train.routeNumber),
                    state = trainMarkerState,
                    anchor = Offset(0.5f, 0.94f),
                    title = selectedTrain.name,
                    snippet = snippet,
                    zIndex = 2f,
                ) {
                    TrainMapMarker(routeNumber = train.routeNumber)
                }
            }
        }
        selectedStation?.let { station ->
            val stationMarkerState = rememberUpdatedMarkerState(
                position = LatLng(station.lat, station.lon),
            )
            val stationTitle = selectedTrain?.times
                ?.firstOrNull { stop -> stop.code == station.code }
                ?.name
                ?: station.name
            MarkerComposable(
                keys = arrayOf(station.code),
                state = stationMarkerState,
                anchor = Offset(0.5f, 0.94f),
                title = stationTitle,
                zIndex = 1f,
                onClick = {
                    onStationMarkerClick(station)
                    false
                },
            ) {
                StationMapMarker(stationCode = station.code)
            }
        }
    }
}
