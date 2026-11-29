package com.ondeviceaistudio.feature.aiavailability.presentation

import com.ondeviceaistudio.domain.model.AiFeatureStatus

data class AiAvailabilityUiState(
    val featureStatuses: List<AiFeatureStatus> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastCheckedAt: Long? = null
)