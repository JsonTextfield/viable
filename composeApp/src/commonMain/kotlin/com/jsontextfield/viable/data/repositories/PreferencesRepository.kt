package com.jsontextfield.viable.data.repositories

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.jsontextfield.viable.ui.model.ContrastMode
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.TimeFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PreferencesRepository(private val dataStore: DataStore<Preferences>) :
    IPreferencesRepository {
    override fun getTimeFormat(): Flow<TimeFormat> {
        return dataStore.data.map { preferences ->
            TimeFormat.entries.firstOrNull {
                it.ordinal == preferences[intPreferencesKey(TIME_FORMAT_KEY)]
            } ?: TimeFormat.RELATIVE
        }
    }

    override suspend fun setTimeFormat(timeFormat: TimeFormat) {
        dataStore.edit { preferences ->
            val key = intPreferencesKey(TIME_FORMAT_KEY)
            preferences[key] = timeFormat.ordinal
        }
    }

    override fun getTheme(): Flow<ThemeMode> {
        return dataStore.data.map { preferences ->
            ThemeMode.entries.firstOrNull {
                it.ordinal == preferences[intPreferencesKey(THEME_KEY)]
            } ?: ThemeMode.DEFAULT
        }
    }

    override suspend fun setTheme(theme: ThemeMode) {
        dataStore.edit { preferences ->
            val key = intPreferencesKey(THEME_KEY)
            preferences[key] = theme.ordinal
        }
    }

    override fun getContrast(): Flow<ContrastMode> {
        return dataStore.data.map { preferences ->
            ContrastMode.entries.firstOrNull {
                it.ordinal == preferences[intPreferencesKey(CONTRAST_KEY)]
            } ?: ContrastMode.NORMAL
        }
    }

    override suspend fun setContrast(contrast: ContrastMode) {
        dataStore.edit { preferences ->
            val key = intPreferencesKey(CONTRAST_KEY)
            preferences[key] = contrast.ordinal
        }
    }
}