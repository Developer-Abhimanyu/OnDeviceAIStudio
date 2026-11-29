package com.ondeviceaistudio.feature.translation.presentation

sealed interface TranslationEffect {

    data object NavigateBack : TranslationEffect

    data class ShowMessage(
        val message: String
    ) : TranslationEffect
}