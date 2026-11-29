package com.ondeviceaistudio.feature.translation.presentation

sealed interface TranslationIntent {

    data class InputTextChanged(
        val text: String
    ) : TranslationIntent

    data class SourceLanguageChanged(
        val languageCode: String
    ) : TranslationIntent

    data class TargetLanguageChanged(
        val languageCode: String
    ) : TranslationIntent

    data object CheckAvailability : TranslationIntent

    data object DownloadModel : TranslationIntent

    data object TranslateText : TranslationIntent

    data object SwapLanguages : TranslationIntent

    data object ClearText : TranslationIntent
}