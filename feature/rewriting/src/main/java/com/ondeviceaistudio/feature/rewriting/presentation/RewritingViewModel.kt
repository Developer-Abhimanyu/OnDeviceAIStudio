package com.ondeviceaistudio.feature.rewriting.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.usecase.CheckRewritingAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.RewriteTextUseCase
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
class RewritingViewModel @Inject constructor(
    private val checkAvailabilityUseCase: CheckRewritingAvailabilityUseCase,
    private val rewriteTextUseCase: RewriteTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RewritingUiState())
    val uiState = _uiState.asStateFlow()
    private var availabilityJob: Job? = null

    private val _effect = MutableSharedFlow<RewritingEffect>()
    val effect = _effect.asSharedFlow()

    fun onIntent(intent: RewritingIntent) {
        when (intent) {
            is RewritingIntent.UpdateInputText -> {
                _uiState.update {
                    it.copy(
                        inputText = intent.text,
                        rewrittenText = "",
                        errorMessage = null
                    )
                }
            }


            is RewritingIntent.SelectStyle -> {
                _uiState.update {
                    it.copy(
                        selectedStyle = intent.style,
                        rewrittenText = "",
                        errorMessage = null,
                        availability = RewritingAvailability.UNKNOWN
                    )
                }
                checkModelAvailability()
            }

            RewritingIntent.CheckModelAvailability -> {
                checkModelAvailability()
            }

            RewritingIntent.RewriteText -> {
                rewriteText()
            }

            RewritingIntent.ClearInput -> {
                _uiState.update {
                    it.copy(
                        inputText = "",
                        rewrittenText = "",
                        errorMessage = null
                    )
                }
            }
        }
    }


    private fun checkModelAvailability() {
        availabilityJob?.cancel()

        val selectedStyle = _uiState.value.selectedStyle

        availabilityJob = viewModelScope.launch {
            try {
                val availability = checkAvailabilityUseCase(selectedStyle)

                if (_uiState.value.selectedStyle == selectedStyle) {
                    _uiState.update {
                        it.copy(
                            availability = availability,
                            errorMessage = null
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (_uiState.value.selectedStyle == selectedStyle) {
                    _uiState.update {
                        it.copy(
                            availability = RewritingAvailability.UNKNOWN,
                            errorMessage = exception.message
                                ?: "Unable to check rewriting model availability."
                        )
                    }
                }
            }
        }
    }

    private fun rewriteText() {
        val currentState = _uiState.value
        val input = currentState.inputText.trim()

        if (input.isBlank()) {
            showMessage("Please enter some text to rewrite.")
            return
        }

        if (currentState.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    rewrittenText = "",
                    errorMessage = null
                )
            }

            try {
                val result = rewriteTextUseCase(
                    text = input,
                    style = currentState.selectedStyle
                )

                _uiState.update {
                    it.copy(
                        rewrittenText = result,
                        isLoading = false
                    )
                }

                showMessage("Text rewritten successfully.")

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                val message = exception.message
                    ?: "Unable to rewrite the text."

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = message
                    )
                }

                showMessage(message)
            }
        }
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _effect.emit(RewritingEffect.ShowMessage(message))
        }
    }
}