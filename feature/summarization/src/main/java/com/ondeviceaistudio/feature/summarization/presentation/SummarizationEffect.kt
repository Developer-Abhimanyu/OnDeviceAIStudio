package com.ondeviceaistudio.feature.summarization.presentation

sealed interface SummarizationEffect {

    data object NavigateBack : SummarizationEffect

    data class ShowMessage(
        val message: String
    ) : SummarizationEffect
}