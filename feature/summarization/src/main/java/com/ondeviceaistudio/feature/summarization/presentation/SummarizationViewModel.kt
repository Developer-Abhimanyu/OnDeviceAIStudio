package com.ondeviceaistudio.feature.summarization.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.model.SummarizationAvailability
import com.ondeviceaistudio.domain.usecase.CheckSummarizationAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.SummarizeTextUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SummarizationViewModel @Inject constructor(
    private val checkAvailabilityUseCase:
    CheckSummarizationAvailabilityUseCase,
    private val summarizeTextUseCase: SummarizeTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SummarizationUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<SummarizationEffect>()
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: SummarizationIntent) {
        when (intent) {
            is SummarizationIntent.UpdateInputText -> {
                _uiState.update {
                    it.copy(
                        inputText = intent.text,
                        errorMessage = null
                    )
                }
            }

            SummarizationIntent.CheckModelAvailability -> {
                checkModelAvailability()
            }

            SummarizationIntent.GenerateSummary -> {
                generateSummary()
            }

            SummarizationIntent.ClearInput -> {
                _uiState.update {
                    it.copy(
                        inputText = "",
                        summary = "",
                        errorMessage = null
                    )
                }
            }
        }
    }

    private fun checkModelAvailability() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                val availability = checkAvailabilityUseCase()

                _uiState.update {
                    it.copy(
                        availability = availability,
                        isLoading = false,
                        errorMessage = when (availability) {
                            SummarizationAvailability.AVAILABLE -> null

                            SummarizationAvailability.DOWNLOADABLE ->
                                "The AI model can be downloaded when summarization starts."

                            SummarizationAvailability.DOWNLOADING ->
                                "The AI model is currently downloading."

                            SummarizationAvailability.UNSUPPORTED ->
                                "On-device summarization is not supported on this device."

                            SummarizationAvailability.UNKNOWN ->
                                "Unable to determine AI model availability."
                        }
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Unable to check AI model availability."
                    )
                }
            }
        }
    }

    private fun generateSummary() {
        val input = _uiState.value.inputText.trim()

        if (input.length <= 400) {
            _uiState.update {
                it.copy(
                    errorMessage = "Please enter an article longer than 400 characters."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    summary = "",
                    errorMessage = null
                )
            }

            try {
                val availability = checkAvailabilityUseCase()

                _uiState.update {
                    it.copy(availability = availability)
                }

                if (availability == SummarizationAvailability.UNSUPPORTED ||
                    availability == SummarizationAvailability.UNKNOWN
                ) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "On-device summarization is currently unavailable."
                        )
                    }
                    return@launch
                }

                // ML Kit automatically triggers the required download
                // when inference is requested for a downloadable feature.
                val summary = summarizeTextUseCase(input)

                _uiState.update {
                    it.copy(
                        summary = summary,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Something went wrong while generating the summary."
                    )
                }

                _effect.send(
                    SummarizationEffect.ShowMessage(
                        "Summary generation failed."
                    )
                )
            }
        }
    }
}
