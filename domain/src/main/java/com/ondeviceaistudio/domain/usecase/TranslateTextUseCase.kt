package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.TranslationRepository
import javax.inject.Inject

class TranslateTextUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    suspend operator fun invoke(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): String {
        require(text.isNotBlank()) {
            "Text cannot be empty."
        }

        require(sourceLanguage != targetLanguage) {
            "Source and target languages must be different."
        }

        return repository.translate(
            text = text.trim(),
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
    }
}