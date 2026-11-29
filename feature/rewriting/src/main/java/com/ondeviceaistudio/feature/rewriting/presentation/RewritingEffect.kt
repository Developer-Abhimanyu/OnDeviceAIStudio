package com.ondeviceaistudio.feature.rewriting.presentation

sealed interface RewritingEffect {

    data object NavigateBack : RewritingEffect

    data class ShowMessage(
        val message: String
    ) : RewritingEffect
}