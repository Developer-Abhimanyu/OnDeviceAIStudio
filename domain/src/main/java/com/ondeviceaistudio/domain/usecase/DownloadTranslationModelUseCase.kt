package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.TranslationRepository
import javax.inject.Inject

class DownloadTranslationModelUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    suspend operator fun invoke(
        sourceLanguage: String,
        targetLanguage: String
    ) {
        repository.downloadModel(
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
    }
}