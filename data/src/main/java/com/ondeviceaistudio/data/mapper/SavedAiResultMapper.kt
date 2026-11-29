package com.ondeviceaistudio.data.mapper

import com.ondeviceaistudio.core.database.entity.SavedAiResultEntity
import com.ondeviceaistudio.domain.model.SavedAiResult

fun SavedAiResultEntity.toDomain(): SavedAiResult {
    return SavedAiResult(
        id = id,
        featureType = featureType,
        inputText = inputText,
        outputText = outputText,
        createdAt = createdAt,
        isFavorite = isFavorite
    )
}

fun SavedAiResult.toEntity(): SavedAiResultEntity {
    return SavedAiResultEntity(
        id = id,
        featureType = featureType,
        inputText = inputText,
        outputText = outputText,
        createdAt = createdAt,
        isFavorite = isFavorite
    )
}