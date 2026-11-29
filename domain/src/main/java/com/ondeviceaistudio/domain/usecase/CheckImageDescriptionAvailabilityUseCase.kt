package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.ImageDescriptionAvailability
import com.ondeviceaistudio.domain.repository.ImageDescriptionRepository
import javax.inject.Inject

class CheckImageDescriptionAvailabilityUseCase @Inject constructor(
    private val repository: ImageDescriptionRepository
) {
    suspend operator fun invoke(): ImageDescriptionAvailability {
        return repository.checkAvailability()
    }
}