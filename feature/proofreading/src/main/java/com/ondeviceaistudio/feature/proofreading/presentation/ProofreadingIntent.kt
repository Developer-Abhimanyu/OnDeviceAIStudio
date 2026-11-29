package com.ondeviceaistudio.feature.proofreading.presentation

sealed interface ProofreadingIntent {

    data class UpdateInputText(
        val text: String
    ) : ProofreadingIntent

    data object CheckModelAvailability : ProofreadingIntent

    data object ProofreadText : ProofreadingIntent

    data object ClearInput : ProofreadingIntent
}
