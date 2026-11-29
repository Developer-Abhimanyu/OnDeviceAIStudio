package com.ondeviceaistudio.domain.model

data class AiFeatureStatus(
    val feature: AiFeature,
    val availability: AiFeatureAvailability,
    val message: String? = null
)