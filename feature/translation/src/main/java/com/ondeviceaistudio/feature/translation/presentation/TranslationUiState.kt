package com.ondeviceaistudio.feature.translation.presentation

import com.ondeviceaistudio.domain.model.TranslationAvailability

data class TranslationUiState(
    val inputText: String = "",
    val translatedText: String = "",
    val sourceLanguage: String = "en",
    val targetLanguage: String = "hi",
    val availability: TranslationAvailability =
        TranslationAvailability.UNKNOWN,
    val isCheckingAvailability: Boolean = false,
    val isDownloadingModel: Boolean = false,
    val isTranslating: Boolean = false,
    val errorMessage: String? = null
)