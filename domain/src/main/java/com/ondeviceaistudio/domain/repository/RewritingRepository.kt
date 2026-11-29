package com.ondeviceaistudio.domain.repository

import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle

interface RewritingRepository {

    suspend fun checkAvailability(
        style: RewritingStyle
    ): RewritingAvailability

    suspend fun rewrite(
        text: String,
        style: RewritingStyle
    ): String
}
