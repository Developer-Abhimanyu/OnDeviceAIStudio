package com.ondeviceaistudio.feature.aiavailability.presentation

sealed interface AiAvailabilityEffect {
    data object NavigateBack : AiAvailabilityEffect

    data class ShowMessage(
        val message: String
    ) : AiAvailabilityEffect
}