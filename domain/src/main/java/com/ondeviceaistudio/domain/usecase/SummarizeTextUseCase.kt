package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.SummarizationRepository

class SummarizeTextUseCase(
    private val repository: SummarizationRepository
) {
    suspend operator fun invoke(text: String): String {
        require(text.isNotBlank()) {
            "Text cannot be empty"
        }

        return repository.summarize(text)
    }
}