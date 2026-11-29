package com.ondeviceaistudio.data.repository

import com.ondeviceaistudio.data.source.MlKitSummarizationDataSource
import com.ondeviceaistudio.domain.model.SummarizationAvailability
import com.ondeviceaistudio.domain.repository.SummarizationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummarizationRepositoryImpl @Inject constructor(
    private val dataSource: MlKitSummarizationDataSource
) : SummarizationRepository {

    override suspend fun checkAvailability(): SummarizationAvailability {
        return dataSource.checkAvailability()
    }

    override suspend fun summarize(text: String): String {
        return dataSource.summarize(text)
    }
}
