package com.jsontextfield.viable.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jsontextfield.viable.data.repositories.IPreferencesRepository
import com.jsontextfield.viable.ui.model.ContrastMode
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.TimeFormat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(private val preferencesRepository: IPreferencesRepository) : ViewModel() {

    private val _uiState: MutableStateFlow<SettingsUiState> = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        combine(
            preferencesRepository.getTheme(),
            preferencesRepository.getContrast(),
            preferencesRepository.getTimeFormat(),
        ) { theme, contrast, timeFormat ->
            _uiState.update {
                it.copy(
                    theme = theme,
                    contrast = contrast,
                    timeFormat = timeFormat,
                )
            }
        }.launchIn(viewModelScope)
    }

    fun setTheme(theme: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setTheme(theme)
        }
    }

    fun setContrast(contrast: ContrastMode) {
        viewModelScope.launch {
            preferencesRepository.setContrast(contrast)
        }
    }

    fun setTimeFormat(timeFormat: TimeFormat) {
        viewModelScope.launch {
            preferencesRepository.setTimeFormat(timeFormat)
        }
    }

}

data class SettingsUiState(
    val theme: ThemeMode = ThemeMode.DEFAULT,
    val contrast: ContrastMode = ContrastMode.NORMAL,
    val timeFormat: TimeFormat = TimeFormat.RELATIVE,
)