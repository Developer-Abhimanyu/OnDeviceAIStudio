package com.ondeviceaistudio.domain.repository

import com.ondeviceaistudio.domain.model.TranslationAvailability

interface TranslationRepository {

    suspend fun checkAvailability(
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationAvailability

    suspend fun downloadModel(
        sourceLanguage: String,
        targetLanguage: String
    )

    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): String
}