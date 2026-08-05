package com.jsontextfield.viable.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jsontextfield.viable.ui.components.BannerAd
import com.jsontextfield.viable.ui.components.CountdownTimer
import com.jsontextfield.viable.ui.components.StopsList
import com.jsontextfield.viable.ui.components.TrainComboBox
import com.jsontextfield.viable.ui.components.ViableMap
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.Train
import com.jsontextfield.viable.ui.viewmodels.ViableViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.round_settings_24
import viable.composeapp.generated.resources.settings

@OptIn(ExperimentalMaterial3Api::class)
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
    val selectedTrain = viableState.selectedTrain
    val shouldMoveCamera = viableState.shouldMoveCamera
    val selectedStation = viableState.selectedStation
    val trains = viableState.trains.sortedByDescending { it.isEnabled }
    val routeLine = viableState.routeLine

    LaunchedEffect(selectedTrain) {
        selectedTrain?.let { train ->
            // Initial stop selection
            if (selectedStation == null) {
                train.nextStop?.let(onStopSelected)
                //listState.scrollToItem(max(0, train.times?.indexOfFirst { it == train.nextStop } ?: 0))
            }
        }
    }
    if (isPortrait) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        TrainComboBox(
                            items = trains,
                            selectedItem = selectedTrain,
                            onItemSelected = onTrainSelected,
                        )
                    },
                    actions = {
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                painterResource(Res.drawable.round_settings_24),
                                contentDescription = stringResource(Res.string.settings),
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (viableState.isAdEnabled) {
                    BannerAd(
                        modifier = Modifier.fillMaxWidth().padding(
                            start = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateStartPadding(LayoutDirection.Ltr),
                            bottom = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateBottomPadding(),
                        )
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier.padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                    end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                )
            ) {
                Box(
                    modifier = Modifier.weight(5 / 12f),
                ) {
                    ViableMap(
                        shouldMoveCamera = shouldMoveCamera,
                        selectedTrain = selectedTrain,
                        selectedStation = selectedStation,
                        routeLine = routeLine,
                        theme = settingsState.theme,
                    )
                    CountdownTimer(
                        timeRemaining = timeRemaining,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(
                                end = WindowInsets.safeDrawing.asPaddingValues()
                                    .calculateEndPadding(LayoutDirection.Ltr)
                            )
                            .padding(8.dp),
                    )
                }
                StopsList(
                    stops = selectedTrain?.times ?: emptyList(),
                    alerts = selectedTrain?.alerts ?: emptyList(),
                    timeFormat = settingsState.timeFormat,
                    selectedStation = selectedStation,
                    modifier = Modifier.weight(7 / 12f),
                    listState = listState,
                    onItemClick = onStopSelected
                )
            }
        }
    } else {
        val screenWidth = LocalWindowInfo.current.containerDpSize.width
        Scaffold { innerPadding ->
            Row {
                Column(
                    Modifier
                        .widthIn(min = 320.dp, max = 400.dp)
                        .width(screenWidth / 4)
                        .padding(top = innerPadding.calculateTopPadding())
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TrainComboBox(
                            items = trains,
                            selectedItem = selectedTrain,
                            onItemSelected = onTrainSelected,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                painterResource(Res.drawable.round_settings_24),
                                contentDescription = stringResource(Res.string.settings),
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        StopsList(
                            stops = selectedTrain?.times ?: emptyList(),
                            alerts = selectedTrain?.alerts ?: emptyList(),
                            selectedStation = selectedStation,
                            listState = listState,
                            onItemClick = onStopSelected,
                        )
                        if (viableState.isAdEnabled) {
                            BannerAd(
                                modifier = Modifier.align(Alignment.BottomCenter).padding(
                                    start = WindowInsets.safeDrawing.asPaddingValues()
                                        .calculateStartPadding(LayoutDirection.Ltr),
                                    bottom = WindowInsets.safeDrawing.asPaddingValues()
                                        .calculateBottomPadding(),
                                )
                            )
                        }
                    }
                }
                Box(Modifier.fillMaxWidth()) {
                    ViableMap(
                        shouldMoveCamera = shouldMoveCamera,
                        selectedTrain = selectedTrain,
                        selectedStation = selectedStation,
                        routeLine = routeLine,
                        isPortrait = false,
                        theme = settingsState.theme,
                    )
                    CountdownTimer(
                        timeRemaining = timeRemaining,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = innerPadding.calculateTopPadding())
                            .padding(8.dp)
                            .padding(
                                end = innerPadding.calculateEndPadding(LayoutDirection.Ltr),
                                bottom = innerPadding.calculateBottomPadding(),
                            ),
                    )
                }
            }
        }
    }
}