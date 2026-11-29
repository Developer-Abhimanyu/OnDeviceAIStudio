package com.ondeviceaistudio.feature.image.presentation

import com.ondeviceaistudio.domain.model.ImageDescriptionAvailability

data class ImageDescriptionUiState(
    val selectedImageBytes: ByteArray? = null,
    val imageDescription: String = "",
    val availability: ImageDescriptionAvailability =
        ImageDescriptionAvailability.UNKNOWN,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)