package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.SavedAiResult
import com.ondeviceaistudio.domain.repository.SavedAiResultRepository

class UpdateAiResultUseCase(
    private val repository: SavedAiResultRepository
) {
    suspend operator fun invoke(
        result: SavedAiResult
    ) {
        repository.updateResult(result)
    }
}
