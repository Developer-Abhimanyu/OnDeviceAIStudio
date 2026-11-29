package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.SavedAiResultRepository

class DeleteAiResultUseCase(
    private val repository: SavedAiResultRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteResult(id)
    }
}