package com.ondeviceaistudio.feature.editor.presentation

import com.ondeviceaistudio.domain.model.RewritingStyle

sealed interface EditorIntent {

    data class UpdateTitle(
        val title: String
    ) : EditorIntent

    data class UpdateContent(
        val content: String
    ) : EditorIntent

    data class UpdateSelectedText(
        val selectedText: String
    ) : EditorIntent

    // Proofreading
    data object ProofreadText : EditorIntent

    data object ApplyProofreadingResult : EditorIntent

    data object DismissProofreadingResult : EditorIntent

    // Summarization
    data object SummarizeText : EditorIntent

    data object ApplySummarizationResult : EditorIntent

    data object DismissSummarizationResult : EditorIntent

    // Rewriting
    data class SelectRewritingStyle(
        val style: RewritingStyle
    ) : EditorIntent

    data object RewriteText : EditorIntent

    data object ApplyRewritingResult : EditorIntent

    data object DismissRewritingResult : EditorIntent

    // Document management
    data object SaveDocument : EditorIntent

    data object LoadDocuments : EditorIntent

    data class OpenDocument(
        val documentId: Long
    ) : EditorIntent

    data class DeleteDocument(
        val documentId: Long
    ) : EditorIntent

    data object CreateNewDocument : EditorIntent

    data object ClearEditor : EditorIntent

    data object ClearMessages : EditorIntent
}
