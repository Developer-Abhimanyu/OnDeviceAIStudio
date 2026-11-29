package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle
import com.ondeviceaistudio.domain.repository.RewritingRepository
import javax.inject.Inject

class CheckRewritingAvailabilityUseCase @Inject constructor(
    private val repository: RewritingRepository
) {
    suspend operator fun invoke(
        style: RewritingStyle
    ): RewritingAvailability {
        return repository.checkAvailability(style)
    }
}
