package com.ondeviceaistudio.data.source

import android.content.Context
import android.graphics.BitmapFactory
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.imagedescription.ImageDescription
import com.google.mlkit.genai.imagedescription.ImageDescriptionRequest
import com.google.mlkit.genai.imagedescription.ImageDescriber
import com.google.mlkit.genai.imagedescription.ImageDescriberOptions
import com.ondeviceaistudio.domain.model.ImageDescriptionAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.guava.await

@Singleton
class MlKitImageDescriptionDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    suspend fun checkAvailability(): ImageDescriptionAvailability {
        val describer = createImageDescriber()

        return try {
            when (describer.checkFeatureStatus().await()) {
                FeatureStatus.AVAILABLE ->
                    ImageDescriptionAvailability.AVAILABLE

                FeatureStatus.DOWNLOADABLE ->
                    ImageDescriptionAvailability.DOWNLOADABLE

                FeatureStatus.DOWNLOADING ->
                    ImageDescriptionAvailability.DOWNLOADING

                FeatureStatus.UNAVAILABLE ->
                    ImageDescriptionAvailability.UNSUPPORTED

                else ->
                    ImageDescriptionAvailability.UNKNOWN
            }
        } finally {
            describer.close()
        }
    }

    suspend fun describeImage(imageBytes: ByteArray): String {
        require(imageBytes.isNotEmpty()) {
            "Image data cannot be empty."
        }

        val bitmap = BitmapFactory.decodeByteArray(
            imageBytes,
            0,
            imageBytes.size
        ) ?: throw IllegalArgumentException(
            "Unable to decode the selected image."
        )

        val describer = createImageDescriber()

        return try {
            val request = ImageDescriptionRequest
                .builder(bitmap)
                .build()

            val result = describer.runInference(request).await()

            result.description.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException(
                    "The image description model returned an empty result."
                )
        } finally {
            try {
                describer.close()
            } finally {
                bitmap.recycle()
            }
        }
    }

    private fun createImageDescriber(): ImageDescriber {
        val options = ImageDescriberOptions
            .builder(context)
            .build()

        return ImageDescription.getClient(options)
    }
}
