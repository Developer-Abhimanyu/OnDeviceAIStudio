package com.ondeviceaistudio.feature.speech.presentation

sealed interface SpeechToTextIntent {

    data object CheckAvailability : SpeechToTextIntent

    data object StartListening : SpeechToTextIntent

    data object ClearText : SpeechToTextIntent
}