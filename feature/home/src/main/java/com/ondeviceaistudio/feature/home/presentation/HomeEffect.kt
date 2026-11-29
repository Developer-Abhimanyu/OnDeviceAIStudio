package com.ondeviceaistudio.feature.home.presentation

sealed interface HomeEffect {

    data object NavigateToEditor : HomeEffect

    data object NavigateToSummarization : HomeEffect

    data object NavigateToProofreading : HomeEffect

    data object NavigateToRewriting : HomeEffect

    data object NavigateToImageDescription : HomeEffect

    data object NavigateToSpeechToText : HomeEffect

    data object NavigateToTranslation : HomeEffect

    data object NavigateToAiAvailability : HomeEffect
}
