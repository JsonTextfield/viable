package com.jsontextfield.viable.ui

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.jsontextfield.viable.ui.screens.MainScreen
import com.jsontextfield.viable.ui.screens.SettingsScreen
import com.jsontextfield.viable.ui.theme.ViableTheme
import com.jsontextfield.viable.ui.viewmodels.ViableViewModel
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.compose.viewmodel.koinViewModel


private val config = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Home::class, Home.serializer())
            subclass(Settings::class, Settings.serializer())
        }
    }
}

@Composable
fun App(viewModel: ViableViewModel = koinViewModel<ViableViewModel>()) {
    val backStack = rememberNavBackStack(config, Home)
    val settingsState by viewModel.settingsState.collectAsState()
    val timeRemaining by viewModel.timeRemaining.collectAsState()
    val size = LocalWindowInfo.current.containerDpSize
    ViableTheme(
        theme = settingsState.theme,
        contrast = settingsState.contrast,
    ) {
        NavDisplay(
            backStack = backStack,
            entryProvider = entryProvider {
                entry<Home> {
                    MainScreen(
                        viableViewModel = viewModel,
                        isPortrait = size.height >= size.width,
                        onTrainSelected = viewModel::onTrainSelected,
                        onStopSelected = viewModel::onStopSelected,
                        timeRemaining = { timeRemaining },
                        onNavigateToSettings = {
                            backStack.add(Settings)
                        },
                    )
                }
                entry<Settings>(
                    metadata = metadata {
                        put(NavDisplay.TransitionKey) {
                            slideInHorizontally(initialOffsetX = { it }) togetherWith
                                    slideOutHorizontally(targetOffsetX = { -it })
                        }
                        put(NavDisplay.PopTransitionKey) {
                            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                                    slideOutHorizontally(targetOffsetX = { it })
                        }
                        put(NavDisplay.PredictivePopTransitionKey) {
                            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                                    slideOutHorizontally(targetOffsetX = { it })
                        }
                    }
                ) {
                    SettingsScreen(onBackPressed = { backStack.removeLastOrNull() })
                }
            }
        )
    }
}