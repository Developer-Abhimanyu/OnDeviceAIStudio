package com.ondeviceaistudio.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_ai_results")
data class SavedAiResultEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val featureType: String,

    val inputText: String,

    val outputText: String,

    val createdAt: Long = System.currentTimeMillis(),

    val isFavorite: Boolean = false
)