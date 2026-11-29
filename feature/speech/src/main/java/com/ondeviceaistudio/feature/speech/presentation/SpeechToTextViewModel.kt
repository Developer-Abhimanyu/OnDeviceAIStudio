
package com.ondeviceaistudio.feature.speech.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.usecase.CheckSpeechToTextAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.StartSpeechToTextUseCase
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
class SpeechToTextViewModel @Inject constructor(
    private val checkAvailabilityUseCase: CheckSpeechToTextAvailabilityUseCase,
    private val startSpeechToTextUseCase: StartSpeechToTextUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpeechToTextUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<SpeechToTextEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: SpeechToTextIntent) {
        when (intent) {
            SpeechToTextIntent.CheckAvailability -> {
                checkAvailability()
            }

            SpeechToTextIntent.StartListening -> {
                startListening()
            }

            SpeechToTextIntent.ClearText -> {
                _uiState.update {
                    it.copy(
                        recognizedText = "",
                        errorMessage = null
                    )
                }
            }
        }
    }

    private fun checkAvailability() {
        viewModelScope.launch {
            try {
                val availability = checkAvailabilityUseCase()

                _uiState.update {
                    it.copy(
                        availability = availability,
                        errorMessage = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = exception.message
                            ?: "Unable to check speech recognition availability."
                    )
                }
            }
        }
    }

    private fun startListening() {
        if (_uiState.value.isListening) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isListening = true,
                    errorMessage = null
                )
            }

            try {
                val recognizedText = startSpeechToTextUseCase()

                _uiState.update {
                    it.copy(
                        recognizedText = recognizedText,
                        isListening = false
                    )
                }
            } catch (exception: CancellationException) {
                _uiState.update {
                    it.copy(isListening = false)
                }
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isListening = false,
                        errorMessage = exception.message
                            ?: "Speech recognition failed."
                    )
                }
            }
        }
    }
}
