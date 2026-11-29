package com.ondeviceaistudio.data.repository

import com.ondeviceaistudio.data.source.MlKitRewritingDataSource
import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle
import com.ondeviceaistudio.domain.repository.RewritingRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RewritingRepositoryImpl @Inject constructor(
    private val dataSource: MlKitRewritingDataSource
) : RewritingRepository {

    override suspend fun checkAvailability(
        style: RewritingStyle
    ): RewritingAvailability {
        return dataSource.checkAvailability(style)
    }

    override suspend fun rewrite(
        text: String,
        style: RewritingStyle
    ): String {
        return dataSource.rewrite(text, style)
    }
}
