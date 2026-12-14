package com.jsontextfield.viable.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.jsontextfield.viable.data.database.IViaRailDatabase
import com.jsontextfield.viable.data.database.LazyViaRailDatabase
import com.jsontextfield.viable.data.database.getDatabaseBuilder
import com.jsontextfield.viable.data.database.getRoomDatabase
import com.jsontextfield.viable.data.repositories.IPreferencesRepository
import com.jsontextfield.viable.data.repositories.PreferencesRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module {
    return module {
        single<DataStore<Preferences>> {
            createDataStore(androidContext())
        }
        single<IPreferencesRepository> {
            PreferencesRepository(get<DataStore<Preferences>>())
        }
        single<IViaRailDatabase> {
            LazyViaRailDatabase {
                getRoomDatabase(getDatabaseBuilder(androidContext()))
            }
        }
    }
}

fun createDataStore(context: Context): DataStore<Preferences> = createDataStore(
    producePath = { context.filesDir.resolve(dataStoreFileName).absolutePath }
)