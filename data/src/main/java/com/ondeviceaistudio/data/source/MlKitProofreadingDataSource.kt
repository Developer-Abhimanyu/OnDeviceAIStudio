package com.ondeviceaistudio.data.source

import android.content.Context
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.proofreading.Proofreading
import com.google.mlkit.genai.proofreading.ProofreadingRequest
import com.google.mlkit.genai.proofreading.Proofreader
import com.google.mlkit.genai.proofreading.ProofreaderOptions
import com.ondeviceaistudio.domain.model.ProofreadingAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.guava.await

@Singleton
class MlKitProofreadingDataSource @Inject constructor(
    @ApplicationContext context: Context
) {
    private val proofreader: Proofreader

    init {
        val options = ProofreaderOptions.builder(context)
            .setInputType(ProofreaderOptions.InputType.KEYBOARD)
            .setLanguage(ProofreaderOptions.Language.ENGLISH)
            .build()

        proofreader = Proofreading.getClient(options)
    }

    suspend fun checkAvailability(): ProofreadingAvailability {
        return when (proofreader.checkFeatureStatus().await()) {
            FeatureStatus.AVAILABLE ->
                ProofreadingAvailability.AVAILABLE

            FeatureStatus.DOWNLOADABLE ->
                ProofreadingAvailability.DOWNLOADABLE

            FeatureStatus.DOWNLOADING ->
                ProofreadingAvailability.DOWNLOADING

            FeatureStatus.UNAVAILABLE ->
                ProofreadingAvailability.UNSUPPORTED

            else ->
                ProofreadingAvailability.UNKNOWN
        }
    }

    suspend fun proofread(text: String): String {
        val request = ProofreadingRequest.builder(text).build()

        val results = proofreader.runInference(request).await().results

        return results.firstOrNull()?.text
            ?: text
    }

    fun close() {
        proofreader.close()
    }
}
