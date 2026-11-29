package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.SavedAiResult
import com.ondeviceaistudio.domain.repository.SavedAiResultRepository

class SaveAiResultUseCase(
    private val repository: SavedAiResultRepository
) {
    suspend operator fun invoke(
        result: SavedAiResult
    ): Long {
        return repository.saveResult(result)
    }
}