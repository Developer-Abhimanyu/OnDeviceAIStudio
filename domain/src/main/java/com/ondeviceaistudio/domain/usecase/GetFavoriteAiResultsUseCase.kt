package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.SavedAiResult
import com.ondeviceaistudio.domain.repository.SavedAiResultRepository
import kotlinx.coroutines.flow.Flow

class GetFavoriteAiResultsUseCase(
    private val repository: SavedAiResultRepository
) {
    operator fun invoke(): Flow<List<SavedAiResult>> {
        return repository.getFavoriteResults()
    }
}