package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.TranslationAvailability
import com.ondeviceaistudio.domain.repository.TranslationRepository
import javax.inject.Inject

class CheckTranslationAvailabilityUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    suspend operator fun invoke(
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationAvailability {
        return repository.checkAvailability(
            sourceLanguage,
            targetLanguage
        )
    }
}