package com.ondeviceaistudio.feature.image.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ondeviceaistudio.domain.usecase.CheckImageDescriptionAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.DescribeImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ImageDescriptionViewModel @Inject constructor(
    private val checkAvailabilityUseCase: CheckImageDescriptionAvailabilityUseCase,
    private val describeImageUseCase: DescribeImageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImageDescriptionUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<ImageDescriptionEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: ImageDescriptionIntent) {
        when (intent) {
            is ImageDescriptionIntent.SelectImage -> {
                _uiState.update {
                    it.copy(
                        selectedImageBytes = intent.imageBytes,
                        imageDescription = "",
                        errorMessage = null
                    )
                }
            }

            ImageDescriptionIntent.CheckModelAvailability -> {
                checkModelAvailability()
            }

            ImageDescriptionIntent.DescribeImage -> {
                describeImage()
            }

            ImageDescriptionIntent.ClearImage -> {
                _uiState.update {
                    it.copy(
                        selectedImageBytes = null,
                        imageDescription = "",
                        errorMessage = null,
                        isLoading = false
                    )
                }
            }

            is ImageDescriptionIntent.ImageSelectionFailed -> {
                _uiState.update {
                    it.copy(
                        selectedImageBytes = null,
                        imageDescription = "",
                        errorMessage = intent.message
                    )
                }
            }
        }
    }

    private fun checkModelAvailability() {
        viewModelScope.launch {
            try {
                val availability = checkAvailabilityUseCase()
                _uiState.update {
                    it.copy(availability = availability)
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = exception.message
                            ?: "Unable to check model availability."
                    )
                }
            }
        }
    }

    private fun describeImage() {
        val imageBytes = _uiState.value.selectedImageBytes

        if (imageBytes == null) {
            sendEffect(
                ImageDescriptionEffect.ShowMessage(
                    "Please select an image first."
                )
            )
            return
        }

        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    imageDescription = "",
                    errorMessage = null
                )
            }

            try {
                val description = describeImageUseCase(imageBytes)

                _uiState.update {
                    it.copy(
                        imageDescription = description,
                        isLoading = false
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Unable to describe the selected image."
                    )
                }
            }
        }
    }

    private fun sendEffect(effect: ImageDescriptionEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}