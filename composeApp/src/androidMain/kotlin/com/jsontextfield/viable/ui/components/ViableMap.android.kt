package com.jsontextfield.viable.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.jsontextfield.viable.data.database.entities.Shape
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.Train
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.text.StringEscapeUtils
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.arrived
import viable.composeapp.generated.resources.departed
import viable.composeapp.generated.resources.next_stop

private const val MARKER_IMAGE_SCALE = 3f
private const val MARKER_IMAGE_SIZE_PX = 200f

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

    val trainBitmap = rememberMarkerBitmap("files/train.png")
    val stationBitmap = rememberMarkerBitmap("files/station.png")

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
        val trainIcon = remember(trainBitmap) {
            trainBitmap?.let { BitmapDescriptorFactory.fromBitmap(it) }
        }
        val stationIcon = remember(stationBitmap) {
            stationBitmap?.let { BitmapDescriptorFactory.fromBitmap(it) }
        }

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
            if (train.lat != null && train.lng != null && trainIcon != null) {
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
                Marker(
                    state = trainMarkerState,
                    icon = trainIcon,
                    title = selectedTrain.name,
                    snippet = snippet,
                    zIndex = 2f,
                )
            }
        }
        if (selectedStation != null && stationIcon != null) {
            val stationMarkerState = rememberUpdatedMarkerState(
                position = LatLng(selectedStation.lat, selectedStation.lon),
            )
            val stationTitle = selectedTrain?.times
                ?.firstOrNull { stop -> stop.code == selectedStation.code }
                ?.name
                ?: selectedStation.name
            Marker(
                state = stationMarkerState,
                icon = stationIcon,
                title = stationTitle,
                zIndex = 1f,
                onClick = {
                    onStationMarkerClick(selectedStation)
                    false
                },
            )
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun rememberMarkerBitmap(resourcePath: String): Bitmap? {
    val density = LocalDensity.current
    val targetSizePx = remember(density) {
        with(density) { (MARKER_IMAGE_SIZE_PX / MARKER_IMAGE_SCALE).dp.roundToPx() }
    }
    val bitmap by produceState<Bitmap?>(initialValue = null, resourcePath, targetSizePx) {
        value = withContext(Dispatchers.IO) {
            val bytes = Res.readBytes(resourcePath)
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
            if (decoded.width == targetSizePx && decoded.height == targetSizePx) {
                decoded
            } else {
                Bitmap.createScaledBitmap(decoded, targetSizePx, targetSizePx, true).also { scaled ->
                    if (scaled !== decoded) {
                        decoded.recycle()
                    }
                }
            }
        }
    }
    return bitmap
}
