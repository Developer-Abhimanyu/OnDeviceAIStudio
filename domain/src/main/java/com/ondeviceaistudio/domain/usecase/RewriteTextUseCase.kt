package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.RewritingStyle
import com.ondeviceaistudio.domain.repository.RewritingRepository
import javax.inject.Inject

class RewriteTextUseCase @Inject constructor(
    private val repository: RewritingRepository
) {
    suspend operator fun invoke(
        text: String,
        style: RewritingStyle
    ): String {
        require(text.isNotBlank()) {
            "Text cannot be empty."
        }

        return repository.rewrite(text, style)
    }
}
