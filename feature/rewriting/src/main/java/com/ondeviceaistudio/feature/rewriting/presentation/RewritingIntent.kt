package com.ondeviceaistudio.feature.rewriting.presentation

import com.ondeviceaistudio.domain.model.RewritingStyle

sealed interface RewritingIntent {

    data class UpdateInputText(
        val text: String
    ) : RewritingIntent

    data class SelectStyle(
        val style: RewritingStyle
    ) : RewritingIntent

    data object CheckModelAvailability : RewritingIntent

    data object RewriteText : RewritingIntent

    data object ClearInput : RewritingIntent
}