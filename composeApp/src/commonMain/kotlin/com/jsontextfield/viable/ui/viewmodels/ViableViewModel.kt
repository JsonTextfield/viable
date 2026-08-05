package com.jsontextfield.viable.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jsontextfield.viable.data.database.entities.Shape
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.data.repositories.IPreferencesRepository
import com.jsontextfield.viable.data.repositories.ITrainRepository
import com.jsontextfield.viable.network.FeatureFlagApi
import com.jsontextfield.viable.network.isAdEnabled
import com.jsontextfield.viable.network.model.toUiModel
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.Train
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.io.IOException

class ViableViewModel(
    private val repo: ITrainRepository,
    private val prefs: IPreferencesRepository,
    private val featureFlagApi: FeatureFlagApi,
) : ViewModel() {

    private var _settingsState: MutableStateFlow<SettingsUiState> =
        MutableStateFlow(SettingsUiState())
    val settingsState: StateFlow<SettingsUiState> get() = _settingsState.asStateFlow()


    private var _viableState: MutableStateFlow<ViableState> = MutableStateFlow(ViableState())
    val viableState: StateFlow<ViableState> get() = _viableState.asStateFlow()

    private var _timeRemaining: MutableStateFlow<Int> = MutableStateFlow(0)
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()

    private var timerJob: Job? = null

    init {
        combine(
            prefs.getTheme(),
            prefs.getContrast(),
            prefs.getTimeFormat(),
        ) { theme, contrast, timeFormat ->
            _settingsState.update {
                it.copy(theme = theme, contrast = contrast, timeFormat = timeFormat)
            }
        }.launchIn(viewModelScope)
        timerJob = timerJob ?: viewModelScope.launch {
            while (true) {
                if (timeRemaining.value <= 0) {
                    try {
                        val data = repo.getTrains().map { it.toUiModel() }
                        _viableState.update {
                            it.copy(trains = data)
                        }
                        (data.firstOrNull { it.number == viableState.value.selectedTrain?.number }
                            ?: data.firstOrNull { it.isEnabled })?.let(::onTrainSelected)
                        _timeRemaining.value = 30_000
                    } catch (e: IOException) {
                        _timeRemaining.value = 1000
                    }
                } else {
                    delay(1000)
                    _timeRemaining.value -= 1000
                }
            }
        }
        viewModelScope.launch {
            val isAdEnabled = try {
                isAdEnabled(featureFlagApi)
            } catch (_: Exception) {
                false
            }
            _viableState.update {
                it.copy(
                    isAdEnabled = isAdEnabled
                )
            }
        }
    }

    fun stop() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        timerJob?.cancel()
        timerJob = null
        super.onCleared()
    }

    fun onTrainSelected(train: Train?) {
        viewModelScope.launch {
            _viableState.update {
                // If the selected train changes, reset the selected station and get the new route line
                val selectedTrainChanged =
                    train?.name != viableState.value.selectedTrain?.name
                it.copy(
                    selectedTrain = train,
                    shouldMoveCamera = selectedTrainChanged,
                    selectedStation = if (selectedTrainChanged) null else it.selectedStation,
                    routeLine = if (selectedTrainChanged && train != null) {
                        withContext(Dispatchers.IO) {
                            repo.getLine(train.routeNumber)
                        }
                    } else {
                        it.routeLine
                    },
                )
            }
        }
    }

    fun onStopSelected(stop: Stop?) {
        viewModelScope.launch {
            _viableState.update {
                it.copy(
                    selectedStation = stop?.let { s -> repo.getStation(s.code.orEmpty()) }
                )
            }
        }
    }
}

data class ViableState(
    val trains: List<Train> = emptyList(),
    val selectedTrain: Train? = null,
    val selectedStation: Station? = null,
    val routeLine: List<Shape> = emptyList(),
    val shouldMoveCamera: Boolean = false,
    val isAdEnabled: Boolean = false,
)
