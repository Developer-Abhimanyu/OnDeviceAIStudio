package com.ondeviceaistudio.domain.repository

import com.ondeviceaistudio.domain.model.SummarizationAvailability

interface SummarizationRepository {

    suspend fun checkAvailability(): SummarizationAvailability

    suspend fun summarize(text: String): String
}