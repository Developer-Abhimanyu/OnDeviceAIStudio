package com.ondeviceaistudio.feature.home.presentation

sealed interface HomeIntent {

    data object LoadHome : HomeIntent

    data object OpenEditor : HomeIntent

    data object OpenSummarization : HomeIntent

    data object OpenProofreading : HomeIntent

    data object OpenRewriting : HomeIntent

    data object OpenImageDescription : HomeIntent

    data object OpenSpeechToText : HomeIntent

    data object OpenTranslation : HomeIntent

    data object OpenAiAvailability : HomeIntent
}
