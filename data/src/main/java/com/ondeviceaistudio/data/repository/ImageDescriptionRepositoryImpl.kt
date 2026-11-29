package com.ondeviceaistudio.data.repository

import com.ondeviceaistudio.data.source.MlKitImageDescriptionDataSource
import com.ondeviceaistudio.domain.model.ImageDescriptionAvailability
import com.ondeviceaistudio.domain.repository.ImageDescriptionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageDescriptionRepositoryImpl @Inject constructor(
    private val dataSource: MlKitImageDescriptionDataSource
) : ImageDescriptionRepository {

    override suspend fun checkAvailability(): ImageDescriptionAvailability {
        return dataSource.checkAvailability()
    }

    override suspend fun describeImage(imageBytes: ByteArray): String {
        return dataSource.describeImage(imageBytes)
    }
}
