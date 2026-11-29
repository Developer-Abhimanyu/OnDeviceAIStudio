package com.ondeviceaistudio.feature.proofreading.presentation

import com.ondeviceaistudio.domain.model.ProofreadingAvailability

data class ProofreadingUiState(
    val inputText: String = "",
    val correctedText: String = "",
    val isLoading: Boolean = false,
    val availability: ProofreadingAvailability =
        ProofreadingAvailability.UNKNOWN,
    val errorMessage: String? = null
)
