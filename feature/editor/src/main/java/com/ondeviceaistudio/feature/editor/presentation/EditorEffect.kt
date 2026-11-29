package com.ondeviceaistudio.feature.editor.presentation

sealed interface EditorEffect {

    data object NavigateBack : EditorEffect

    data class ShowMessage(
        val message: String
    ) : EditorEffect

    data object NavigateToSummarization : EditorEffect

    data object NavigateToProofreading : EditorEffect

    data object NavigateToRewriting : EditorEffect
}
