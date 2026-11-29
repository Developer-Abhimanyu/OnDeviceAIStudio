package com.ondeviceaistudio.data.repository

import com.ondeviceaistudio.data.source.SpeechToTextDataSource
import com.ondeviceaistudio.domain.model.SpeechToTextAvailability
import com.ondeviceaistudio.domain.repository.SpeechToTextRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeechToTextRepositoryImpl @Inject constructor(
    private val dataSource: SpeechToTextDataSource
) : SpeechToTextRepository {

    override suspend fun checkAvailability(): SpeechToTextAvailability {
        return dataSource.checkAvailability()
    }

    override suspend fun startListening(): String {
        return dataSource.startListening()
    }
}