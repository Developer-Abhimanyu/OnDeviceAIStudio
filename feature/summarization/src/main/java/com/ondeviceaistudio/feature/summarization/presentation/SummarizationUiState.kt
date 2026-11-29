package com.ondeviceaistudio.feature.summarization.presentation

import com.ondeviceaistudio.domain.model.SummarizationAvailability

data class SummarizationUiState(
    val inputText: String = "",
    val summary: String = "",
    val isLoading: Boolean = false,
    val availability: SummarizationAvailability =
        SummarizationAvailability.UNKNOWN,
    val errorMessage: String? = null
)