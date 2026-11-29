package com.ondeviceaistudio.domain.repository

import com.ondeviceaistudio.domain.model.SavedAiResult
import kotlinx.coroutines.flow.Flow

interface SavedAiResultRepository {

    suspend fun saveResult(
        result: SavedAiResult
    ): Long

    suspend fun updateResult(
        result: SavedAiResult
    )

    suspend fun deleteResult(
        id: Long
    )

    suspend fun getResultById(
        id: Long
    ): SavedAiResult?

    fun getAllResults(): Flow<List<SavedAiResult>>

    fun getFavoriteResults(): Flow<List<SavedAiResult>>

    suspend fun updateFavoriteStatus(
        id: Long,
        isFavorite: Boolean
    )
}