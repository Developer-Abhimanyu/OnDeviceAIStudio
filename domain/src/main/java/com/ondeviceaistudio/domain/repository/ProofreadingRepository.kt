package com.ondeviceaistudio.domain.repository

import com.ondeviceaistudio.domain.model.ProofreadingAvailability

interface ProofreadingRepository {

    suspend fun checkAvailability(): ProofreadingAvailability

    suspend fun proofread(text: String): String
}
