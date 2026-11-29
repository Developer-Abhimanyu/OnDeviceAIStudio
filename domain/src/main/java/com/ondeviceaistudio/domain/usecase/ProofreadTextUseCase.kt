package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.ProofreadingRepository
import javax.inject.Inject

class ProofreadTextUseCase @Inject constructor(
    private val repository: ProofreadingRepository
) {
    suspend operator fun invoke(text: String): String {
        require(text.isNotBlank()) {
            "Text cannot be empty."
        }

        return repository.proofread(text)
    }
}
