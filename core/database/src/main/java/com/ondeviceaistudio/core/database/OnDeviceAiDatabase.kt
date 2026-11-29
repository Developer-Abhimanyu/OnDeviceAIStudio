package com.ondeviceaistudio.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ondeviceaistudio.core.database.dao.SavedAiResultDao
import com.ondeviceaistudio.core.database.entity.SavedAiResultEntity

@Database(
    entities = [
        SavedAiResultEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class OnDeviceAiDatabase : RoomDatabase() {
    abstract fun savedAiResultDao(): SavedAiResultDao
}