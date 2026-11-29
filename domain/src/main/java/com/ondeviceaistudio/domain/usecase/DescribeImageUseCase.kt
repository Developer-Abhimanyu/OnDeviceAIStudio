package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.repository.ImageDescriptionRepository
import javax.inject.Inject

class DescribeImageUseCase @Inject constructor(
    private val repository: ImageDescriptionRepository
) {
    suspend operator fun invoke(imageBytes: ByteArray): String {
        require(imageBytes.isNotEmpty()) {
            "Image data cannot be empty."
        }

        return repository.describeImage(imageBytes)
    }
}