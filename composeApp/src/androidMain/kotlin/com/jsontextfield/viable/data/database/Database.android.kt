package com.jsontextfield.viable.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.FileOutputStream

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<ViaRailRoomDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("viarail.db")
    if (!dbFile.exists()) {
        dbFile.parentFile?.mkdirs()
        val tempFile = appContext.getDatabasePath("viarail.db.tmp")
        appContext.assets.open("via.db").use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        if (!tempFile.renameTo(dbFile)) {
            tempFile.delete()
            error("Failed to initialize database file")
        }
    }
    return Room.databaseBuilder<ViaRailRoomDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}