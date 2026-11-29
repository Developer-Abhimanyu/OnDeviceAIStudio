package com.ondeviceaistudio.feature.rewriting.presentation

import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle

data class RewritingUiState(
    val inputText: String = "",
    val rewrittenText: String = "",
    val selectedStyle: RewritingStyle = RewritingStyle.REPHRASE,
    val availability: RewritingAvailability = RewritingAvailability.UNKNOWN,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)