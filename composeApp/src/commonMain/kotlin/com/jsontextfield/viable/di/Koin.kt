package com.jsontextfield.viable.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.jsontextfield.viable.data.database.IViaRailDatabase
import com.jsontextfield.viable.data.repositories.ITrainRepository
import com.jsontextfield.viable.data.repositories.TrainRepository
import com.jsontextfield.viable.network.FeatureFlagApi
import com.jsontextfield.viable.network.TrainService
import com.jsontextfield.viable.ui.viewmodels.SettingsViewModel
import com.jsontextfield.viable.ui.viewmodels.ViableViewModel
import okio.Path.Companion.toPath
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

expect fun platformModule(): Module

val networkModule = module {
    singleOf(::TrainService)
}

val dataModule = module {
    single<ITrainRepository> {
        TrainRepository(
            get<IViaRailDatabase>(),
            get<TrainService>(),
        )
    }
    single<FeatureFlagApi> {
        FeatureFlagApi()
    }
}

val viewModelModule = module {
    viewModelOf(::ViableViewModel)
    viewModelOf(::SettingsViewModel)
}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            networkModule,
            dataModule,
            viewModelModule,
            platformModule(),
        )
    }
}

fun createDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = { producePath().toPath() }
    )

internal const val dataStoreFileName = "viable.preferences_pb"
