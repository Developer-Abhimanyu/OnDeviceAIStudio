package com.ondeviceaistudio.feature.translation.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.model.TranslationAvailability
import com.ondeviceaistudio.domain.usecase.CheckTranslationAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.DownloadTranslationModelUseCase
import com.ondeviceaistudio.domain.usecase.TranslateTextUseCase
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
class TranslationViewModel @Inject constructor(
    private val checkAvailabilityUseCase: CheckTranslationAvailabilityUseCase,
    private val downloadTranslationModelUseCase: DownloadTranslationModelUseCase,
    private val translateTextUseCase: TranslateTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TranslationUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<TranslationEffect>()
    val effect = _effect.asSharedFlow()

    private var availabilityJob: Job? = null
    private var downloadJob: Job? = null
    private var translationJob: Job? = null

    fun onIntent(intent: TranslationIntent) {
        when (intent) {

            is TranslationIntent.InputTextChanged -> {
                _uiState.update {
                    it.copy(
                        inputText = intent.text,
                        translatedText = "",
                        errorMessage = null
                    )
                }
            }

            is TranslationIntent.SourceLanguageChanged -> {
                updateLanguages(
                    sourceLanguage = intent.languageCode,
                    targetLanguage = _uiState.value.targetLanguage
                )
            }

            is TranslationIntent.TargetLanguageChanged -> {
                updateLanguages(
                    sourceLanguage = _uiState.value.sourceLanguage,
                    targetLanguage = intent.languageCode
                )
            }

            TranslationIntent.CheckAvailability -> {
                checkModelAvailability()
            }

            TranslationIntent.DownloadModel -> {
                downloadModel()
            }

            TranslationIntent.TranslateText -> {
                translateText()
            }

            TranslationIntent.SwapLanguages -> {
                val currentState = _uiState.value

                updateLanguages(
                    sourceLanguage = currentState.targetLanguage,
                    targetLanguage = currentState.sourceLanguage
                )
            }

            TranslationIntent.ClearText -> {
                translationJob?.cancel()

                _uiState.update {
                    it.copy(
                        inputText = "",
                        translatedText = "",
                        errorMessage = null,
                        isTranslating = false
                    )
                }
            }
        }
    }

    private fun updateLanguages(
        sourceLanguage: String,
        targetLanguage: String
    ) {
        if (sourceLanguage == targetLanguage) {
            showMessage("Please select two different languages.")
            return
        }

        availabilityJob?.cancel()
        translationJob?.cancel()

        _uiState.update {
            it.copy(
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage,
                translatedText = "",
                availability = TranslationAvailability.UNKNOWN,
                isCheckingAvailability = false,
                isTranslating = false,
                errorMessage = null
            )
        }

        checkModelAvailability()
    }

    private fun checkModelAvailability() {
        availabilityJob?.cancel()

        val currentState = _uiState.value
        val sourceLanguage = currentState.sourceLanguage
        val targetLanguage = currentState.targetLanguage

        if (sourceLanguage == targetLanguage) {
            showMessage("Please select two different languages.")
            return
        }

        availabilityJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingAvailability = true,
                    errorMessage = null
                )
            }

            try {
                val availability = checkAvailabilityUseCase(
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage
                )

                if (isSameLanguagePair(sourceLanguage, targetLanguage)) {
                    _uiState.update {
                        it.copy(
                            availability = availability,
                            isCheckingAvailability = false
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (isSameLanguagePair(sourceLanguage, targetLanguage)) {
                    _uiState.update {
                        it.copy(
                            availability = TranslationAvailability.UNKNOWN,
                            isCheckingAvailability = false,
                            errorMessage = exception.message
                                ?: "Unable to check translation model availability."
                        )
                    }
                }
            }
        }
    }

    private fun downloadModel() {
        val currentState = _uiState.value

        if (currentState.isDownloadingModel) return

        if (currentState.sourceLanguage == currentState.targetLanguage) {
            showMessage("Please select two different languages.")
            return
        }

        if (currentState.availability == TranslationAvailability.AVAILABLE) {
            showMessage("Translation models are already available.")
            return
        }

        val sourceLanguage = currentState.sourceLanguage
        val targetLanguage = currentState.targetLanguage

        downloadJob?.cancel()

        downloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDownloadingModel = true,
                    errorMessage = null
                )
            }

            try {
                downloadTranslationModelUseCase(
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage
                )

                val availability = checkAvailabilityUseCase(
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage
                )

                if (isSameLanguagePair(sourceLanguage, targetLanguage)) {
                    _uiState.update {
                        it.copy(
                            availability = availability,
                            isDownloadingModel = false
                        )
                    }

                    if (availability == TranslationAvailability.AVAILABLE) {
                        showMessage("Translation models downloaded successfully.")
                    } else {
                        showMessage("Translation models are not yet available.")
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (isSameLanguagePair(sourceLanguage, targetLanguage)) {
                    _uiState.update {
                        it.copy(
                            isDownloadingModel = false,
                            errorMessage = exception.message
                                ?: "Unable to download translation models."
                        )
                    }

                    showMessage(
                        exception.message
                            ?: "Unable to download translation models."
                    )
                }
            }
        }
    }

    private fun translateText() {
        val currentState = _uiState.value
        val input = currentState.inputText.trim()

        if (input.isBlank()) {
            showMessage("Please enter some text to translate.")
            return
        }

        if (currentState.sourceLanguage == currentState.targetLanguage) {
            showMessage("Please select two different languages.")
            return
        }

        if (currentState.availability != TranslationAvailability.AVAILABLE) {
            showMessage("Please download the translation models first.")
            return
        }

        if (currentState.isTranslating) return

        val sourceLanguage = currentState.sourceLanguage
        val targetLanguage = currentState.targetLanguage

        translationJob?.cancel()

        translationJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isTranslating = true,
                    translatedText = "",
                    errorMessage = null
                )
            }

            try {
                val result = translateTextUseCase(
                    text = input,
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage
                )

                if (isSameLanguagePair(sourceLanguage, targetLanguage)) {
                    _uiState.update {
                        it.copy(
                            translatedText = result,
                            isTranslating = false
                        )
                    }

                    showMessage("Text translated successfully.")
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (isSameLanguagePair(sourceLanguage, targetLanguage)) {
                    val message = exception.message
                        ?: "Unable to translate the text."

                    _uiState.update {
                        it.copy(
                            isTranslating = false,
                            errorMessage = message
                        )
                    }

                    showMessage(message)
                }
            }
        }
    }

    private fun isSameLanguagePair(
        sourceLanguage: String,
        targetLanguage: String
    ): Boolean {
        val currentState = _uiState.value

        return currentState.sourceLanguage == sourceLanguage &&
                currentState.targetLanguage == targetLanguage
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _effect.emit(TranslationEffect.ShowMessage(message))
        }
    }
}