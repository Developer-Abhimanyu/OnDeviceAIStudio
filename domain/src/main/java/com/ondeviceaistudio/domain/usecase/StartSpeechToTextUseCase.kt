package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.SpeechToTextRepository
import javax.inject.Inject

class StartSpeechToTextUseCase @Inject constructor(
    private val repository: SpeechToTextRepository
) {
    suspend operator fun invoke(): String {
        return repository.startListening()
    }
}