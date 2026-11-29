package com.ondeviceaistudio.feature.image.presentation

sealed interface ImageDescriptionEffect {

    data object NavigateBack : ImageDescriptionEffect

    data class ShowMessage(
        val message: String
    ) : ImageDescriptionEffect
}