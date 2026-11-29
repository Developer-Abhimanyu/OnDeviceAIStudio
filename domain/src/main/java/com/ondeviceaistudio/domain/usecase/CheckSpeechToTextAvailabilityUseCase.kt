package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.SpeechToTextAvailability
import com.ondeviceaistudio.domain.repository.SpeechToTextRepository
import javax.inject.Inject

class CheckSpeechToTextAvailabilityUseCase @Inject constructor(
    private val repository: SpeechToTextRepository
) {
    suspend operator fun invoke(): SpeechToTextAvailability {
        return repository.checkAvailability()
    }
}