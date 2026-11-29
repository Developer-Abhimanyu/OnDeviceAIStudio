package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.SavedAiResultRepository

class UpdateFavoriteStatusUseCase(
    private val repository: SavedAiResultRepository
) {
    suspend operator fun invoke(
        id: Long,
        isFavorite: Boolean
    ) {
        repository.updateFavoriteStatus(
            id = id,
            isFavorite = isFavorite
        )
    }
}