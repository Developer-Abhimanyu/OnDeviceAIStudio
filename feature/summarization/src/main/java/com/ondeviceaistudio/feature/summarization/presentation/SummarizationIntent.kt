package com.ondeviceaistudio.feature.summarization.presentation

sealed interface SummarizationIntent {

    data class UpdateInputText(
        val text: String
    ) : SummarizationIntent

    data object CheckModelAvailability : SummarizationIntent

    data object GenerateSummary : SummarizationIntent

    data object ClearInput : SummarizationIntent
}