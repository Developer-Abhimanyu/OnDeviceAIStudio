package com.ondeviceaistudio.data.repository

import com.ondeviceaistudio.core.database.dao.SavedAiResultDao
import com.ondeviceaistudio.data.mapper.toDomain
import com.ondeviceaistudio.data.mapper.toEntity
import com.ondeviceaistudio.domain.model.SavedAiResult
import com.ondeviceaistudio.domain.repository.SavedAiResultRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SavedAiResultRepositoryImpl @Inject constructor(
    private val savedAiResultDao: SavedAiResultDao
) : SavedAiResultRepository {

    override suspend fun saveResult(
        result: SavedAiResult
    ): Long {
        return savedAiResultDao.insertResult(
            result.toEntity()
        )
    }

    override suspend fun updateResult(
        result: SavedAiResult
    ) {
        savedAiResultDao.updateResult(
            result.toEntity()
        )
    }

    override suspend fun deleteResult(
        id: Long
    ) {
        savedAiResultDao.deleteResultById(id)
    }

    override suspend fun getResultById(
        id: Long
    ): SavedAiResult? {
        return savedAiResultDao
            .getResultById(id)
            ?.toDomain()
    }

    override fun getAllResults(): Flow<List<SavedAiResult>> {
        return savedAiResultDao
            .getAllResults()
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }

    override fun getFavoriteResults(): Flow<List<SavedAiResult>> {
        return savedAiResultDao
            .getFavoriteResults()
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }

    override suspend fun updateFavoriteStatus(
        id: Long,
        isFavorite: Boolean
    ) {
        savedAiResultDao.updateFavoriteStatus(
            id = id,
            isFavorite = isFavorite
        )
    }
}