package com.ondeviceaistudio.feature.speech.presentation

sealed interface SpeechToTextEffect {

    data object NavigateBack : SpeechToTextEffect

    data class ShowMessage(
        val message: String
    ) : SpeechToTextEffect
}