package com.ondeviceaistudio.data.repository

import com.ondeviceaistudio.data.source.MlKitProofreadingDataSource
import com.ondeviceaistudio.domain.model.ProofreadingAvailability
import com.ondeviceaistudio.domain.repository.ProofreadingRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProofreadingRepositoryImpl @Inject constructor(
    private val dataSource: MlKitProofreadingDataSource
) : ProofreadingRepository {

    override suspend fun checkAvailability(): ProofreadingAvailability {
        return dataSource.checkAvailability()
    }

    override suspend fun proofread(text: String): String {
        return dataSource.proofread(text)
    }
}
