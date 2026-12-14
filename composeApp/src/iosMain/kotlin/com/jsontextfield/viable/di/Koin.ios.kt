package com.jsontextfield.viable.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.jsontextfield.viable.data.database.IViaRailDatabase
import com.jsontextfield.viable.data.database.LazyViaRailDatabase
import com.jsontextfield.viable.data.database.getDatabaseBuilder
import com.jsontextfield.viable.data.database.getRoomDatabase
import com.jsontextfield.viable.data.repositories.IPreferencesRepository
import com.jsontextfield.viable.data.repositories.ITrainRepository
import com.jsontextfield.viable.data.repositories.PreferencesRepository
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask

actual fun platformModule(): Module {
    return module {
        single<IPreferencesRepository> {
            PreferencesRepository(
                dataStore = createDataStore(),
            )
        }
        single<IViaRailDatabase> {
            LazyViaRailDatabase {
                getRoomDatabase(getDatabaseBuilder())
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
fun createDataStore(): DataStore<Preferences> = createDataStore(
    producePath = {
        val appGroupId = "group.com.jsontextfield.viable"

        val sharedContainer: NSURL? =
            NSFileManager.defaultManager.containerURLForSecurityApplicationGroupIdentifier(appGroupId)

        val baseURL = sharedContainer ?: NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null,
        )
        requireNotNull(baseURL).path + "/$dataStoreFileName"
    }
)

class WidgetHelper : KoinComponent {
    val trainRepository: ITrainRepository by inject()
}