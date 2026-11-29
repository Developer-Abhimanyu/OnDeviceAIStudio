package com.ondeviceaistudio.feature.speech.presentation

import com.ondeviceaistudio.domain.model.SpeechToTextAvailability

data class SpeechToTextUiState(
    val recognizedText: String = "",
    val availability: SpeechToTextAvailability =
        SpeechToTextAvailability.UNKNOWN,
    val isListening: Boolean = false,
    val errorMessage: String? = null
)