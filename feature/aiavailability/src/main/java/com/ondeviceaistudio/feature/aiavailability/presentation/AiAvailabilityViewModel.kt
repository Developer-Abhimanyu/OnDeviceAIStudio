package com.ondeviceaistudio.feature.aiavailability.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.usecase.GetAiFeatureStatusesUseCase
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
class AiAvailabilityViewModel @Inject constructor(
    private val getAiFeatureStatusesUseCase: GetAiFeatureStatusesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiAvailabilityUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<AiAvailabilityEffect>()
    val effect = _effect.asSharedFlow()

    private var availabilityJob: Job? = null

    init {
        checkAvailability()
    }

    fun onIntent(intent: AiAvailabilityIntent) {
        when (intent) {
            AiAvailabilityIntent.CheckAvailability -> {
                checkAvailability()
            }

            AiAvailabilityIntent.RetryAvailabilityCheck -> {
                checkAvailability()
            }
        }
    }

    private fun checkAvailability() {
        if (availabilityJob?.isActive == true) return

        availabilityJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val statuses = getAiFeatureStatusesUseCase()

                _uiState.update {
                    it.copy(
                        featureStatuses = statuses,
                        isLoading = false,
                        errorMessage = null,
                        lastCheckedAt = System.currentTimeMillis()
                    )
                }

                showMessage("AI feature availability updated.")

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                val message = exception.message
                    ?: "Unable to check AI feature availability."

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
            _effect.emit(
                AiAvailabilityEffect.ShowMessage(message)
            )
        }
    }
}
