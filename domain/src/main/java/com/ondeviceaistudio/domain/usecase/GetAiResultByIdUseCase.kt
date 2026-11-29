package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.SavedAiResult
import com.ondeviceaistudio.domain.repository.SavedAiResultRepository

class GetAiResultByIdUseCase(
    private val repository: SavedAiResultRepository
) {
    suspend operator fun invoke(id: Long): SavedAiResult? {
        return repository.getResultById(id)
    }
}