package com.jsontextfield.viable.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.ui.components.BannerAd
import com.jsontextfield.viable.ui.components.CountdownTimer
import com.jsontextfield.viable.ui.components.StopsList
import com.jsontextfield.viable.ui.components.TrainComboBox
import com.jsontextfield.viable.ui.components.ViableMap
import com.jsontextfield.viable.ui.components.stopListItemIndex
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.Train
import com.jsontextfield.viable.ui.viewmodels.ViableViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.round_settings_24
import viable.composeapp.generated.resources.settings

@Composable
fun MainScreen(
    viableViewModel: ViableViewModel = koinViewModel<ViableViewModel>(),
    timeRemaining: () -> Int,
    onTrainSelected: (Train?) -> Unit,
    onStopSelected: (Stop?) -> Unit,
    isPortrait: Boolean = true,
    onNavigateToSettings: () -> Unit = {},
) {
    val viableState by viableViewModel.viableState.collectAsState()
    val settingsState by viableViewModel.settingsState.collectAsState()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val selectedTrain = viableState.selectedTrain
    val shouldMoveCamera = viableState.shouldMoveCamera
    val selectedStation = viableState.selectedStation
    val trains = viableState.trains.sortedByDescending { it.isEnabled }
    val routeLine = viableState.routeLine

    val onStationMarkerClick: (Station) -> Unit = { station ->
        val targetIndex = stopListItemIndex(
            selectedTrain = selectedTrain,
            alerts = selectedTrain?.alerts ?: emptyList(),
            stops = selectedTrain?.times ?: emptyList(),
            stationCode = station.code,
        )
        if (targetIndex != null) {
            coroutineScope.launch {
                listState.animateScrollToItem(targetIndex)
            }
        }
    }

    LaunchedEffect(selectedTrain) {
        selectedTrain?.let { train ->
            if (selectedStation == null) {
                train.nextStop?.let(onStopSelected)
            }
        }
    }

    if (isPortrait) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(
                                start = WindowInsets.safeDrawing.asPaddingValues()
                                    .calculateStartPadding(LayoutDirection.Ltr) + 12.dp,
                                end = WindowInsets.safeDrawing.asPaddingValues()
                                    .calculateEndPadding(LayoutDirection.Ltr) + 12.dp,
                                top = 8.dp,
                                bottom = 10.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TrainComboBox(
                            items = trains,
                            selectedItem = selectedTrain,
                            onItemSelected = onTrainSelected,
                            modifier = Modifier.weight(1f),
                        )
                        SettingsActionButton(onClick = onNavigateToSettings)
                    }
                }
            },
            bottomBar = {
                if (viableState.isAdEnabled) {
                    BannerAd(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = WindowInsets.safeDrawing.asPaddingValues()
                                    .calculateStartPadding(LayoutDirection.Ltr),
                                bottom = WindowInsets.safeDrawing.asPaddingValues()
                                    .calculateBottomPadding(),
                            ),
                    )
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding(),
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.42f),
                ) {
                    ViableMap(
                        shouldMoveCamera = shouldMoveCamera,
                        selectedTrain = selectedTrain,
                        selectedStation = selectedStation,
                        routeLine = routeLine,
                        theme = settingsState.theme,
                        onStationMarkerClick = onStationMarkerClick,
                    )
                    CountdownTimer(
                        timeRemaining = timeRemaining,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(
                                end = WindowInsets.safeDrawing.asPaddingValues()
                                    .calculateEndPadding(LayoutDirection.Ltr) + 12.dp,
                                top = 12.dp,
                            ),
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.58f),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    StopsList(
                        selectedTrain = selectedTrain,
                        stops = selectedTrain?.times ?: emptyList(),
                        alerts = selectedTrain?.alerts ?: emptyList(),
                        timeFormat = settingsState.timeFormat,
                        selectedStation = selectedStation,
                        modifier = Modifier.fillMaxSize(),
                        listState = listState,
                        onItemClick = onStopSelected,
                    )
                }
            }
        }
    } else {
        val screenWidth = LocalWindowInfo.current.containerDpSize.width
        Scaffold(containerColor = MaterialTheme.colorScheme.surface) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .widthIn(min = 340.dp, max = 420.dp)
                        .width(screenWidth * 0.34f)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding()),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = WindowInsets.safeDrawing.asPaddingValues()
                                        .calculateStartPadding(LayoutDirection.Ltr) + 12.dp,
                                    end = 12.dp,
                                    top = 10.dp,
                                    bottom = 10.dp,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TrainComboBox(
                                items = trains,
                                selectedItem = selectedTrain,
                                onItemSelected = onTrainSelected,
                                modifier = Modifier.weight(1f),
                            )
                            SettingsActionButton(onClick = onNavigateToSettings)
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            StopsList(
                                selectedTrain = selectedTrain,
                                stops = selectedTrain?.times ?: emptyList(),
                                alerts = selectedTrain?.alerts ?: emptyList(),
                                timeFormat = settingsState.timeFormat,
                                selectedStation = selectedStation,
                                listState = listState,
                                onItemClick = onStopSelected,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (viableState.isAdEnabled) {
                                BannerAd(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(
                                            start = WindowInsets.safeDrawing.asPaddingValues()
                                                .calculateStartPadding(LayoutDirection.Ltr),
                                            bottom = WindowInsets.safeDrawing.asPaddingValues()
                                                .calculateBottomPadding(),
                                        ),
                                )
                            }
                        }
                    }
                }
                VerticalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ViableMap(
                        shouldMoveCamera = shouldMoveCamera,
                        selectedTrain = selectedTrain,
                        selectedStation = selectedStation,
                        routeLine = routeLine,
                        isPortrait = false,
                        theme = settingsState.theme,
                        onStationMarkerClick = onStationMarkerClick,
                    )
                    CountdownTimer(
                        timeRemaining = timeRemaining,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(
                                top = innerPadding.calculateTopPadding() + 12.dp,
                                end = innerPadding.calculateEndPadding(LayoutDirection.Ltr) + 12.dp,
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(Res.drawable.round_settings_24),
                contentDescription = stringResource(Res.string.settings),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
