package com.ondeviceaistudio.domain.repository

import com.ondeviceaistudio.domain.model.SpeechToTextAvailability

interface SpeechToTextRepository {

    suspend fun checkAvailability(): SpeechToTextAvailability

    suspend fun startListening(): String
}