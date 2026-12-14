package com.jsontextfield.viable.data.database

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.jsontextfield.viable.data.database.entities.Shape
import com.jsontextfield.viable.data.database.entities.Station
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.concurrent.Volatile

fun getRoomDatabase(
    builder: RoomDatabase.Builder<ViaRailRoomDatabase>
): ViaRailRoomDatabase {
    return builder
        .fallbackToDestructiveMigrationOnDowngrade(true)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}

class LazyViaRailDatabase(
    private val createDatabase: suspend () -> ViaRailRoomDatabase,
) : IViaRailDatabase {
    private val mutex = Mutex()

    @Volatile
    private var database: ViaRailRoomDatabase? = null

    private suspend fun getDatabase(): ViaRailRoomDatabase {
        database?.let { return it }
        return mutex.withLock {
            database ?: withContext(Dispatchers.IO) {
                createDatabase().also { database = it }
            }
        }
    }

    override suspend fun getStation(code: String): Station? {
        return getDatabase().getStation(code)
    }

    override suspend fun getPoints(route: String): List<Shape> {
        return getDatabase().getPoints(route)
    }
}