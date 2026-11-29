package com.ondeviceaistudio.data.source

import android.content.Context
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.rewriting.Rewriting
import com.google.mlkit.genai.rewriting.RewritingRequest
import com.google.mlkit.genai.rewriting.Rewriter
import com.google.mlkit.genai.rewriting.RewriterOptions
import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.guava.await

@Singleton
class MlKitRewritingDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    suspend fun checkAvailability(
        style: RewritingStyle
    ): RewritingAvailability {
        val rewriter = createRewriter(style)

        return try {
            when (rewriter.checkFeatureStatus().await()) {
                FeatureStatus.AVAILABLE ->
                    RewritingAvailability.AVAILABLE

                FeatureStatus.DOWNLOADABLE ->
                    RewritingAvailability.DOWNLOADABLE

                FeatureStatus.DOWNLOADING ->
                    RewritingAvailability.DOWNLOADING

                FeatureStatus.UNAVAILABLE ->
                    RewritingAvailability.UNSUPPORTED

                else ->
                    RewritingAvailability.UNKNOWN
            }
        } finally {
            rewriter.close()
        }
    }

    suspend fun rewrite(
        text: String,
        style: RewritingStyle
    ): String {
        val rewriter = createRewriter(style)

        return try {
            val request = RewritingRequest.builder(text).build()

            val result = rewriter.runInference(request).await()

            result.results.firstOrNull()?.text
                ?: throw IllegalStateException(
                    "The rewriting model returned no suggestions."
                )
        } finally {
            rewriter.close()
        }
    }

    private fun createRewriter(style: RewritingStyle): Rewriter {
        val outputType = when (style) {
            RewritingStyle.ELABORATE ->
                RewriterOptions.OutputType.ELABORATE

            RewritingStyle.EMOJIFY ->
                RewriterOptions.OutputType.EMOJIFY

            RewritingStyle.SHORTEN ->
                RewriterOptions.OutputType.SHORTEN

            RewritingStyle.FRIENDLY ->
                RewriterOptions.OutputType.FRIENDLY

            RewritingStyle.PROFESSIONAL ->
                RewriterOptions.OutputType.PROFESSIONAL

            RewritingStyle.REPHRASE ->
                RewriterOptions.OutputType.REPHRASE
        }

        val options = RewriterOptions.builder(context)
            .setOutputType(outputType)
            .setLanguage(RewriterOptions.Language.ENGLISH)
            .build()

        return Rewriting.getClient(options)
    }
}
