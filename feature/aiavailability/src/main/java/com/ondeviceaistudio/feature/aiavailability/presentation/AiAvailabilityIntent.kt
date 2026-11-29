package com.ondeviceaistudio.feature.aiavailability.presentation

sealed interface AiAvailabilityIntent {
    data object CheckAvailability : AiAvailabilityIntent
    data object RetryAvailabilityCheck : AiAvailabilityIntent
}