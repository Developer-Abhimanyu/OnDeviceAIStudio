package com.ondeviceaistudio.feature.proofreading.presentation

sealed interface ProofreadingEffect {

    data object NavigateBack : ProofreadingEffect

    data class ShowMessage(
        val message: String
    ) : ProofreadingEffect
}
