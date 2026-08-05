package com.jsontextfield.viable.data.repositories

import com.jsontextfield.viable.ui.model.ContrastMode
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.TimeFormat
import kotlinx.coroutines.flow.Flow

interface IPreferencesRepository {
    fun getTimeFormat(): Flow<TimeFormat>
    suspend fun setTimeFormat(timeFormat: TimeFormat)

    fun getTheme(): Flow<ThemeMode>
    suspend fun setTheme(theme: ThemeMode)

    fun getContrast(): Flow<ContrastMode>
    suspend fun setContrast(contrast: ContrastMode)
}


const val THEME_KEY = "theme"
const val CONTRAST_KEY = "contrast"
const val TIME_FORMAT_KEY = "timeFormat"
