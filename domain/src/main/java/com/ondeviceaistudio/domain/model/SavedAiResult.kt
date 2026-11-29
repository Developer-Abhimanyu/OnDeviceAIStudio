package com.ondeviceaistudio.domain.model

data class SavedAiResult(
    val id: Long = 0,
    val featureType: String,
    val inputText: String,
    val outputText: String,
    val createdAt: Long,
    val isFavorite: Boolean
)