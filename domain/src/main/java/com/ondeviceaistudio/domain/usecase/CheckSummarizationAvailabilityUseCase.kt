package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.SummarizationAvailability
import com.ondeviceaistudio.domain.repository.SummarizationRepository
import javax.inject.Inject

class CheckSummarizationAvailabilityUseCase @Inject constructor(
    private val repository: SummarizationRepository
) {
    suspend operator fun invoke(): SummarizationAvailability {
        return repository.checkAvailability()
    }
}