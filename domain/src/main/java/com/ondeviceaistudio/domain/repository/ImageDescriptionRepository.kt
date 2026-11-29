package com.ondeviceaistudio.domain.repository

import com.ondeviceaistudio.domain.model.ImageDescriptionAvailability

interface ImageDescriptionRepository {

    suspend fun checkAvailability(): ImageDescriptionAvailability

    suspend fun describeImage(imageBytes: ByteArray): String
}
