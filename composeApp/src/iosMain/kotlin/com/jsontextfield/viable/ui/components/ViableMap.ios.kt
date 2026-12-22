@file:OptIn(ExperimentalComposeUiApi::class)

package com.jsontextfield.viable.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.jsontextfield.viable.data.database.entities.Shape
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.data.database.toNSData
import com.jsontextfield.viable.replaceHtmlEntities
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.Train
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getString
import platform.CoreLocation.CLLocationCoordinate2DMake
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIUserInterfaceStyle
import platform.darwin.NSObject
import swiftPMImport.Viable.composeApp.GMSCameraPosition
import swiftPMImport.Viable.composeApp.GMSMapView
import swiftPMImport.Viable.composeApp.GMSMapViewDelegateProtocol
import swiftPMImport.Viable.composeApp.GMSMarker
import swiftPMImport.Viable.composeApp.GMSMutablePath
import swiftPMImport.Viable.composeApp.GMSPolyline
import swiftPMImport.Viable.composeApp.animateToCameraPosition
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.arrived
import viable.composeapp.generated.resources.departed
import viable.composeapp.generated.resources.next_stop

@OptIn(ExperimentalForeignApi::class, ExperimentalResourceApi::class)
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

    val (red, green, blue, alpha) = MaterialTheme.colorScheme.primary
    val darkTheme = theme == ThemeMode.DARK || (theme == ThemeMode.DEFAULT && isSystemInDarkTheme())
    val mapView = remember {
        GMSMapView().apply {
            setMinZoom(5f, 15f)
        }
    }
    LaunchedEffect(darkTheme) {
        mapView.overrideUserInterfaceStyle = if (darkTheme) {
            UIUserInterfaceStyle.UIUserInterfaceStyleDark
        } else {
            UIUserInterfaceStyle.UIUserInterfaceStyleLight
        }
    }
    val trainMarker = remember {
        GMSMarker().apply {
            runBlocking {
                setIcon(UIImage.imageWithData(Res.readBytes("files/train.png").toNSData(), 3.0))
            }
            setZIndex(2)
            setMap(mapView)
        }
    }
    val stationMarker = remember {
        GMSMarker().apply {
            runBlocking {
                setIcon(UIImage.imageWithData(Res.readBytes("files/station.png").toNSData(), 3.0))
            }
            setZIndex(1)
            setMap(mapView)
        }
    }
    val currentSelectedStation by rememberUpdatedState(selectedStation)
    val currentOnStationMarkerClick by rememberUpdatedState(onStationMarkerClick)
    val mapViewDelegate = remember(stationMarker) {
        object : NSObject(), GMSMapViewDelegateProtocol {
            override fun mapView(mapView: GMSMapView, didTapMarker: GMSMarker): Boolean {
                if (didTapMarker == stationMarker) {
                    currentSelectedStation?.let { currentOnStationMarkerClick(it) }
                }
                return false
            }
        }
    }
    DisposableEffect(mapView, mapViewDelegate) {
        mapView.delegate = mapViewDelegate
        onDispose {
            if (mapView.delegate == mapViewDelegate) {
                mapView.delegate = null
            }
        }
    }
    val route = remember {
        GMSPolyline().apply {
            setStrokeWidth(5.0)
            setStrokeColor(
                UIColor(
                    red = red.toDouble(),
                    green = green.toDouble(),
                    blue = blue.toDouble(),
                    alpha = alpha.toDouble()
                )
            )
            setMap(mapView)
        }
    }

    LaunchedEffect(selectedTrain, selectedStation) {
        selectedTrain?.let { train ->
            if (train.hasLocation) {
                if (shouldMoveCamera) {
                    val cameraUpdate = GMSCameraPosition.cameraWithLatitude(
                        latitude = train.lat!!,
                        longitude = train.lng!!,
                        mapView.camera.zoom,
                    )
                    mapView.animateToCameraPosition(cameraUpdate)
                }

                trainMarker.apply {
                    setPosition(
                        CLLocationCoordinate2DMake(
                            latitude = train.lat!!,
                            longitude = train.lng!!
                        )
                    )
                    setTitle(selectedTrain.name)
                    setSnippet(
                        if (train.departed == false) {
                            getString(Res.string.departed)
                        } else if (train.arrived == true) {
                            getString(Res.string.arrived)
                        } else {
                            getString(
                                Res.string.next_stop, train.nextStop?.name ?: "",
                                train.nextStop?.eta.orEmpty().replaceHtmlEntities(),
                            )
                        },
                    )
                }
            }

            route.apply {
                val path = GMSMutablePath()
                for (shape in routeLine) {
                    path.addLatitude(shape.lat, shape.lon)
                }
                setPath(path)
            }
        }
        selectedStation?.let {
            stationMarker.apply {
                setPosition(
                    CLLocationCoordinate2DMake(
                        latitude = it.lat,
                        longitude = it.lon
                    )
                )
                setTitle(it.name)
            }
        }
    }

    UIKitView(
        modifier = modifier.fillMaxSize(),
        factory = { mapView },
        properties = UIKitInteropProperties(
            interactionMode = UIKitInteropInteractionMode.NonCooperative
        )
    )
}