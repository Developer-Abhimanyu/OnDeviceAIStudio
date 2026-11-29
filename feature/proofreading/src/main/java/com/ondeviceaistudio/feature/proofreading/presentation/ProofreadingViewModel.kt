package com.ondeviceaistudio.feature.proofreading.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.model.ProofreadingAvailability
import com.ondeviceaistudio.domain.usecase.CheckProofreadingAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.ProofreadTextUseCase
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
class ProofreadingViewModel @Inject constructor(
    private val checkAvailabilityUseCase:
    CheckProofreadingAvailabilityUseCase,
    private val proofreadTextUseCase: ProofreadTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProofreadingUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<ProofreadingEffect>()
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: ProofreadingIntent) {
        when (intent) {
            is ProofreadingIntent.UpdateInputText -> {
                _uiState.update {
                    it.copy(
                        inputText = intent.text,
                        errorMessage = null
                    )
                }
            }

            ProofreadingIntent.CheckModelAvailability ->
                checkModelAvailability()

            ProofreadingIntent.ProofreadText ->
                proofreadText()

            ProofreadingIntent.ClearInput -> {
                _uiState.update {
                    it.copy(
                        inputText = "",
                        correctedText = "",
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
                            ProofreadingAvailability.AVAILABLE -> null

                            ProofreadingAvailability.DOWNLOADABLE ->
                                "The proofreading model can be downloaded when needed."

                            ProofreadingAvailability.DOWNLOADING ->
                                "The proofreading model is currently downloading."

                            ProofreadingAvailability.UNSUPPORTED ->
                                "On-device proofreading is not supported on this device."

                            ProofreadingAvailability.UNKNOWN ->
                                "Unable to determine proofreading model availability."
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
                            ?: "Unable to check model availability."
                    )
                }
            }
        }
    }

    private fun proofreadText() {
        val input = _uiState.value.inputText.trim()

        if (input.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Please enter some text to proofread.")
            }
            return
        }

        // The GenAI Proofreading API supports fewer than 256 tokens.
        // A later UI step will also guide users about this limit.
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    correctedText = "",
                    errorMessage = null
                )
            }

            try {
                val availability = checkAvailabilityUseCase()

                _uiState.update {
                    it.copy(availability = availability)
                }

                if (
                    availability == ProofreadingAvailability.UNSUPPORTED ||
                    availability == ProofreadingAvailability.UNKNOWN
                ) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage =
                                "On-device proofreading is currently unavailable."
                        )
                    }
                    return@launch
                }

                val correctedText = proofreadTextUseCase(input)

                _uiState.update {
                    it.copy(
                        correctedText = correctedText,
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
                            ?: "Something went wrong while proofreading."
                    )
                }

                _effect.send(
                    ProofreadingEffect.ShowMessage(
                        "Proofreading failed."
                    )
                )
            }
        }
    }
}
