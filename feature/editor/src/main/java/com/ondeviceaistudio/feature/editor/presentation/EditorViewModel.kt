package com.ondeviceaistudio.feature.editor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.model.ProofreadingAvailability
import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle
import com.ondeviceaistudio.domain.model.SavedAiResult
import com.ondeviceaistudio.domain.model.SummarizationAvailability
import com.ondeviceaistudio.domain.usecase.CheckProofreadingAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.CheckRewritingAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.CheckSummarizationAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.DeleteAiResultUseCase
import com.ondeviceaistudio.domain.usecase.GetAiResultByIdUseCase
import com.ondeviceaistudio.domain.usecase.GetAllAiResultsUseCase
import com.ondeviceaistudio.domain.usecase.ProofreadTextUseCase
import com.ondeviceaistudio.domain.usecase.RewriteTextUseCase
import com.ondeviceaistudio.domain.usecase.SaveAiResultUseCase
import com.ondeviceaistudio.domain.usecase.SummarizeTextUseCase
import com.ondeviceaistudio.domain.usecase.UpdateAiResultUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val saveAiResultUseCase: SaveAiResultUseCase,
    private val getAllAiResultsUseCase: GetAllAiResultsUseCase,
    private val getAiResultByIdUseCase: GetAiResultByIdUseCase,
    private val updateAiResultUseCase: UpdateAiResultUseCase,
    private val deleteAiResultUseCase: DeleteAiResultUseCase,
    private val checkProofreadingAvailabilityUseCase:
    CheckProofreadingAvailabilityUseCase,
    private val proofreadTextUseCase: ProofreadTextUseCase,
    private val checkSummarizationAvailabilityUseCase:
    CheckSummarizationAvailabilityUseCase,
    private val summarizeTextUseCase: SummarizeTextUseCase,
    private val checkRewritingAvailabilityUseCase:
    CheckRewritingAvailabilityUseCase,
    private val rewriteTextUseCase: RewriteTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<EditorEffect>()
    val effect = _effect.asSharedFlow()

    private var documentsJob: Job? = null
    private var documentJob: Job? = null
    private var saveJob: Job? = null
    private var deleteJob: Job? = null
    private var proofreadingJob: Job? = null
    private var summarizationJob: Job? = null
    private var rewritingJob: Job? = null

    init {
        loadDocuments()
    }

    fun onIntent(intent: EditorIntent) {
        when (intent) {

            is EditorIntent.UpdateTitle -> {
                _uiState.update {
                    it.copy(
                        title = intent.title,
                        hasUnsavedChanges = true,
                        errorMessage = null,
                        successMessage = null
                    )
                }
            }

            is EditorIntent.UpdateContent -> {
                _uiState.update {
                    it.copy(
                        content = intent.content,
                        hasUnsavedChanges = true,
                        errorMessage = null,
                        successMessage = null
                    )
                }
            }

            is EditorIntent.UpdateSelectedText -> {
                _uiState.update {
                    it.copy(
                        selectedText = intent.selectedText
                    )
                }
            }

            // Proofreading
            EditorIntent.ProofreadText -> proofreadText()

            EditorIntent.ApplyProofreadingResult ->
                applyProofreadingResult()

            EditorIntent.DismissProofreadingResult -> {
                _uiState.update {
                    it.copy(
                        proofreadingResult = "",
                        proofreadingError = null
                    )
                }
            }

            // Summarization
            EditorIntent.SummarizeText -> summarizeText()

            EditorIntent.ApplySummarizationResult ->
                applySummarizationResult()

            EditorIntent.DismissSummarizationResult -> {
                _uiState.update {
                    it.copy(
                        summarizationResult = "",
                        summarizationError = null
                    )
                }
            }

            // Rewriting
            is EditorIntent.SelectRewritingStyle ->
                selectRewritingStyle(intent.style)

            EditorIntent.RewriteText -> rewriteText()

            EditorIntent.ApplyRewritingResult ->
                applyRewritingResult()

            EditorIntent.DismissRewritingResult -> {
                _uiState.update {
                    it.copy(
                        rewritingResult = "",
                        rewritingError = null
                    )
                }
            }

            // Document management
            EditorIntent.SaveDocument -> saveDocument()

            EditorIntent.LoadDocuments -> loadDocuments()

            is EditorIntent.OpenDocument ->
                openDocument(intent.documentId)

            is EditorIntent.DeleteDocument ->
                deleteDocument(intent.documentId)

            EditorIntent.CreateNewDocument -> createNewDocument()

            EditorIntent.ClearEditor -> clearEditor()

            EditorIntent.ClearMessages -> {
                _uiState.update {
                    it.copy(
                        errorMessage = null,
                        successMessage = null,
                        proofreadingError = null,
                        summarizationError = null,
                        rewritingError = null
                    )
                }
            }
        }
    }

    // ---------------------------------------------------------
    // Document Management
    // ---------------------------------------------------------

    private fun loadDocuments() {
        if (documentsJob?.isActive == true) return

        documentsJob = viewModelScope.launch {
            try {
                getAllAiResultsUseCase().collect { results ->
                    _uiState.update {
                        it.copy(
                            savedDocuments = results.filter { result ->
                                result.featureType == EDITOR_FEATURE_TYPE
                            }
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showError(
                    exception.message ?: "Unable to load saved documents."
                )
            }
        }
    }

    private fun openDocument(documentId: Long) {
        if (_uiState.value.isLoading) return

        documentJob?.cancel()
        proofreadingJob?.cancel()
        summarizationJob?.cancel()
        rewritingJob?.cancel()

        documentJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isProofreading = false,
                    isSummarizing = false,
                    isRewriting = false,
                    errorMessage = null,
                    proofreadingResult = "",
                    proofreadingError = null,
                    summarizationResult = "",
                    summarizationError = null,
                    rewritingResult = "",
                    rewritingError = null
                )
            }

            try {
                val document = getAiResultByIdUseCase(documentId)

                if (
                    document == null ||
                    document.featureType != EDITOR_FEATURE_TYPE
                ) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Document not found."
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        documentId = document.id,
                        title = document.inputText,
                        content = document.outputText,
                        selectedText = "",
                        isLoading = false,
                        hasUnsavedChanges = false,
                        errorMessage = null,
                        successMessage = null,
                        proofreadingResult = "",
                        proofreadingError = null,
                        summarizationResult = "",
                        summarizationError = null,
                        rewritingResult = "",
                        rewritingError = null
                    )
                }

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Unable to open document."
                    )
                }
            }
        }
    }

    private fun saveDocument() {
        if (saveJob?.isActive == true) return

        val currentState = _uiState.value
        val title = currentState.title.trim()
        val content = currentState.content.trim()

        if (title.isBlank()) {
            showError("Please enter a document title.")
            return
        }

        if (content.isBlank()) {
            showError("Please enter some document content.")
            return
        }

        saveJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            try {
                val now = System.currentTimeMillis()

                val existingDocument = currentState.documentId?.let {
                    getAiResultByIdUseCase(it)
                }

                if (
                    currentState.documentId != null &&
                    existingDocument == null
                ) {
                    throw IllegalStateException(
                        "The document no longer exists. " +
                                "Please save it as a new document."
                    )
                }

                if (
                    existingDocument != null &&
                    existingDocument.featureType != EDITOR_FEATURE_TYPE
                ) {
                    throw IllegalStateException(
                        "This record is not an Editor document."
                    )
                }

                val document = SavedAiResult(
                    id = currentState.documentId ?: 0L,
                    featureType = EDITOR_FEATURE_TYPE,
                    inputText = title,
                    outputText = content,
                    createdAt = existingDocument?.createdAt ?: now,
                    isFavorite = existingDocument?.isFavorite ?: false
                )

                val savedId = if (currentState.documentId == null) {
                    saveAiResultUseCase(document)
                } else {
                    updateAiResultUseCase(document)
                    currentState.documentId
                }

                _uiState.update {
                    it.copy(
                        documentId = savedId,
                        title = title,
                        content = content,
                        isSaving = false,
                        hasUnsavedChanges = false,
                        successMessage = "Document saved successfully.",
                        errorMessage = null
                    )
                }

                showMessage("Document saved successfully.")

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = exception.message
                            ?: "Unable to save document."
                    )
                }
            }
        }
    }

    private fun deleteDocument(documentId: Long) {
        if (deleteJob?.isActive == true) return

        deleteJob = viewModelScope.launch {
            try {
                deleteAiResultUseCase(documentId)

                if (_uiState.value.documentId == documentId) {
                    proofreadingJob?.cancel()
                    summarizationJob?.cancel()
                    rewritingJob?.cancel()

                    _uiState.update {
                        it.copy(
                            documentId = null,
                            title = "",
                            content = "",
                            selectedText = "",
                            isProofreading = false,
                            isSummarizing = false,
                            isRewriting = false,
                            hasUnsavedChanges = false,
                            proofreadingResult = "",
                            proofreadingError = null,
                            summarizationResult = "",
                            summarizationError = null,
                            rewritingResult = "",
                            rewritingError = null,
                            successMessage = "Document deleted successfully."
                        )
                    }
                }

                showMessage("Document deleted successfully.")

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                showError(
                    exception.message ?: "Unable to delete document."
                )
            }
        }
    }

    private fun createNewDocument() {
        documentJob?.cancel()
        saveJob?.cancel()
        proofreadingJob?.cancel()
        summarizationJob?.cancel()
        rewritingJob?.cancel()

        _uiState.update {
            it.copy(
                documentId = null,
                title = "",
                content = "",
                selectedText = "",
                isLoading = false,
                isSaving = false,
                isProofreading = false,
                proofreadingResult = "",
                proofreadingError = null,
                isSummarizing = false,
                summarizationResult = "",
                summarizationError = null,
                isRewriting = false,
                rewritingResult = "",
                rewritingError = null,
                errorMessage = null,
                successMessage = null,
                hasUnsavedChanges = false
            )
        }
    }

    private fun clearEditor() {
        if (_uiState.value.isSaving) return

        proofreadingJob?.cancel()
        summarizationJob?.cancel()
        rewritingJob?.cancel()

        _uiState.update {
            it.copy(
                documentId = null,
                title = "",
                content = "",
                selectedText = "",
                isProofreading = false,
                proofreadingResult = "",
                proofreadingError = null,
                isSummarizing = false,
                summarizationResult = "",
                summarizationError = null,
                isRewriting = false,
                rewritingResult = "",
                rewritingError = null,
                errorMessage = null,
                successMessage = null,
                hasUnsavedChanges = false
            )
        }
    }

    // ---------------------------------------------------------
    // Proofreading
    // ---------------------------------------------------------

    private fun proofreadText() {
        if (proofreadingJob?.isActive == true) return

        val currentState = _uiState.value

        val input = (
                currentState.selectedText
                    .takeIf { it.isNotBlank() }
                    ?: currentState.content
                ).trim()

        if (input.isBlank()) {
            _uiState.update {
                it.copy(
                    proofreadingError =
                        "Please enter some text to proofread."
                )
            }
            return
        }

        proofreadingJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProofreading = true,
                    proofreadingResult = "",
                    proofreadingError = null
                )
            }

            try {
                val availability =
                    checkProofreadingAvailabilityUseCase()

                if (
                    availability == ProofreadingAvailability.UNSUPPORTED ||
                    availability == ProofreadingAvailability.UNKNOWN
                ) {
                    throw IllegalStateException(
                        "On-device proofreading is currently unavailable. " +
                                "Availability: $availability"
                    )
                }

                val correctedText = proofreadTextUseCase(input)

                _uiState.update {
                    it.copy(
                        isProofreading = false,
                        proofreadingResult = correctedText,
                        proofreadingError = null
                    )
                }

                showMessage("Proofreading completed successfully.")

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isProofreading = false,
                        proofreadingError = exception.message
                            ?: "Unable to proofread text."
                    )
                }

                showMessage("Proofreading failed.")
            }
        }
    }

    private fun applyProofreadingResult() {
        val currentState = _uiState.value
        val result = currentState.proofreadingResult

        if (result.isBlank()) return

        val selectedText = currentState.selectedText

        val updatedContent = if (selectedText.isNotBlank()) {
            val selectionStart =
                currentState.content.indexOf(selectedText)

            if (
                selectionStart < 0 ||
                currentState.content.indexOf(
                    selectedText,
                    selectionStart + selectedText.length
                ) >= 0
            ) {
                _uiState.update {
                    it.copy(
                        proofreadingError =
                            "The selected text is ambiguous. " +
                                    "Please select it again and retry."
                    )
                }
                return
            }

            currentState.content.replaceRange(
                selectionStart,
                selectionStart + selectedText.length,
                result
            )
        } else {
            result
        }

        _uiState.update {
            it.copy(
                content = updatedContent,
                selectedText = "",
                proofreadingResult = "",
                proofreadingError = null,
                hasUnsavedChanges = true
            )
        }

        showMessage(
            "Corrected text applied. Save your document to keep the changes."
        )
    }

    // ---------------------------------------------------------
    // Summarization
    // ---------------------------------------------------------

    private fun summarizeText() {
        if (summarizationJob?.isActive == true) return

        val currentState = _uiState.value

        val input = (
                currentState.selectedText
                    .takeIf { it.isNotBlank() }
                    ?: currentState.content
                ).trim()

        if (input.length <= 400) {
            _uiState.update {
                it.copy(
                    summarizationError =
                        "Please select or enter text longer than 400 characters."
                )
            }
            return
        }

        summarizationJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSummarizing = true,
                    summarizationResult = "",
                    summarizationError = null
                )
            }

            try {
                val availability =
                    checkSummarizationAvailabilityUseCase()

                if (
                    availability == SummarizationAvailability.UNSUPPORTED ||
                    availability == SummarizationAvailability.UNKNOWN
                ) {
                    throw IllegalStateException(
                        "On-device summarization is currently unavailable. " +
                                "Availability: $availability"
                    )
                }

                val summary = summarizeTextUseCase(input)

                _uiState.update {
                    it.copy(
                        isSummarizing = false,
                        summarizationResult = summary,
                        summarizationError = null
                    )
                }

                showMessage("Summary generated successfully.")

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isSummarizing = false,
                        summarizationError = exception.message
                            ?: "Unable to summarize text."
                    )
                }

                showMessage("Summary generation failed.")
            }
        }
    }

    private fun applySummarizationResult() {
        val currentState = _uiState.value
        val result = currentState.summarizationResult

        if (result.isBlank()) return

        val selectedText = currentState.selectedText

        val updatedContent = if (selectedText.isNotBlank()) {
            val selectionStart =
                currentState.content.indexOf(selectedText)

            if (
                selectionStart < 0 ||
                currentState.content.indexOf(
                    selectedText,
                    selectionStart + selectedText.length
                ) >= 0
            ) {
                _uiState.update {
                    it.copy(
                        summarizationError =
                            "The selected text is ambiguous. " +
                                    "Please select it again and retry."
                    )
                }
                return
            }

            currentState.content.replaceRange(
                selectionStart,
                selectionStart + selectedText.length,
                result
            )
        } else {
            result
        }

        _uiState.update {
            it.copy(
                content = updatedContent,
                selectedText = "",
                summarizationResult = "",
                summarizationError = null,
                hasUnsavedChanges = true
            )
        }

        showMessage(
            "Summary applied. Save your document to keep the changes."
        )
    }

    // ---------------------------------------------------------
    // Rewriting
    // ---------------------------------------------------------

    private fun selectRewritingStyle(style: RewritingStyle) {
        rewritingJob?.cancel()

        _uiState.update {
            it.copy(
                selectedRewritingStyle = style,
                isRewriting = false,
                rewritingResult = "",
                rewritingError = null
            )
        }
    }

    private fun rewriteText() {
        if (rewritingJob?.isActive == true) return

        val currentState = _uiState.value

        val input = (
                currentState.selectedText
                    .takeIf { it.isNotBlank() }
                    ?: currentState.content
                ).trim()

        if (input.isBlank()) {
            _uiState.update {
                it.copy(
                    rewritingError = "Please enter some text to rewrite."
                )
            }
            return
        }

        rewritingJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRewriting = true,
                    rewritingResult = "",
                    rewritingError = null
                )
            }

            try {
                val availability =
                    checkRewritingAvailabilityUseCase(
                        currentState.selectedRewritingStyle
                    )

                if (
                    availability == RewritingAvailability.UNSUPPORTED ||
                    availability == RewritingAvailability.UNKNOWN
                ) {
                    throw IllegalStateException(
                        "On-device rewriting is currently unavailable. " +
                                "Availability: $availability"
                    )
                }

                val rewrittenText = rewriteTextUseCase(
                    text = input,
                    style = currentState.selectedRewritingStyle
                )

                _uiState.update {
                    it.copy(
                        isRewriting = false,
                        rewritingResult = rewrittenText,
                        rewritingError = null
                    )
                }

                showMessage("Text rewritten successfully.")

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isRewriting = false,
                        rewritingError = exception.message
                            ?: "Unable to rewrite text."
                    )
                }

                showMessage("Rewriting failed.")
            }
        }
    }

    private fun applyRewritingResult() {
        val currentState = _uiState.value
        val result = currentState.rewritingResult

        if (result.isBlank()) return

        val selectedText = currentState.selectedText

        val updatedContent = if (selectedText.isNotBlank()) {
            val selectionStart =
                currentState.content.indexOf(selectedText)

            if (
                selectionStart < 0 ||
                currentState.content.indexOf(
                    selectedText,
                    selectionStart + selectedText.length
                ) >= 0
            ) {
                _uiState.update {
                    it.copy(
                        rewritingError =
                            "The selected text is ambiguous. " +
                                    "Please select it again and retry."
                    )
                }
                return
            }

            currentState.content.replaceRange(
                selectionStart,
                selectionStart + selectedText.length,
                result
            )
        } else {
            result
        }

        _uiState.update {
            it.copy(
                content = updatedContent,
                selectedText = "",
                rewritingResult = "",
                rewritingError = null,
                hasUnsavedChanges = true
            )
        }

        showMessage(
            "Rewritten text applied. Save your document to keep the changes."
        )
    }

    // ---------------------------------------------------------
    // Messages
    // ---------------------------------------------------------

    private fun showError(message: String) {
        _uiState.update {
            it.copy(errorMessage = message)
        }

        showMessage(message)
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _effect.emit(
                EditorEffect.ShowMessage(message)
            )
        }
    }

    companion object {
        private const val EDITOR_FEATURE_TYPE = "EDITOR"
    }
}
