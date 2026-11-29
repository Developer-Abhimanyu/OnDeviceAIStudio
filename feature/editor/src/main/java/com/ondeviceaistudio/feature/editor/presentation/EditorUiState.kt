package com.ondeviceaistudio.feature.editor.presentation

import com.ondeviceaistudio.domain.model.RewritingStyle
import com.ondeviceaistudio.domain.model.SavedAiResult

data class EditorUiState(
    val documentId: Long? = null,
    val title: String = "",
    val content: String = "",
    val selectedText: String = "",
    val savedDocuments: List<SavedAiResult> = emptyList(),

    // Proofreading state
    val isProofreading: Boolean = false,
    val proofreadingResult: String = "",
    val proofreadingError: String? = null,

    // Summarization state
    val isSummarizing: Boolean = false,
    val summarizationResult: String = "",
    val summarizationError: String? = null,

    // Rewriting state
    val selectedRewritingStyle: RewritingStyle = RewritingStyle.FRIENDLY,
    val isRewriting: Boolean = false,
    val rewritingResult: String = "",
    val rewritingError: String? = null,

    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val hasUnsavedChanges: Boolean = false
)

