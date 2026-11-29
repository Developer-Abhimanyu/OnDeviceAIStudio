package com.ondeviceaistudio.feature.image.presentation

sealed interface ImageDescriptionIntent {

    data class SelectImage(
        val imageBytes: ByteArray
    ) : ImageDescriptionIntent

    data class ImageSelectionFailed(
        val message: String
    ) : ImageDescriptionIntent

    data object CheckModelAvailability : ImageDescriptionIntent

    data object DescribeImage : ImageDescriptionIntent

    data object ClearImage : ImageDescriptionIntent
}