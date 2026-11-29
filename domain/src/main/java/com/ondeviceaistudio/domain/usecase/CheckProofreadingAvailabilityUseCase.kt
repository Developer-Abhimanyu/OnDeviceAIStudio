package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.ProofreadingAvailability
import com.ondeviceaistudio.domain.repository.ProofreadingRepository
import javax.inject.Inject

class CheckProofreadingAvailabilityUseCase @Inject constructor(
    private val repository: ProofreadingRepository
) {
    suspend operator fun invoke(): ProofreadingAvailability {
        return repository.checkAvailability()
    }
}
