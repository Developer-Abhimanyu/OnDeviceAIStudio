package com.ondeviceaistudio.core.database.di

import android.content.Context
import androidx.room.Room
import com.ondeviceaistudio.core.database.OnDeviceAiDatabase
import com.ondeviceaistudio.core.database.dao.SavedAiResultDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideOnDeviceAiDatabase(
        @ApplicationContext context: Context
    ): OnDeviceAiDatabase {
        return Room.databaseBuilder(
            context,
            OnDeviceAiDatabase::class.java,
            "on_device_ai_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideSavedAiResultDao(
        database: OnDeviceAiDatabase
    ): SavedAiResultDao {
        return database.savedAiResultDao()
    }
}