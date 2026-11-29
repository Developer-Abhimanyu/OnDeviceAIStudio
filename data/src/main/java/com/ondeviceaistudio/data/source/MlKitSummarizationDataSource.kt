package com.ondeviceaistudio.data.source

import android.content.Context
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.summarization.Summarization
import com.google.mlkit.genai.summarization.SummarizationRequest
import com.google.mlkit.genai.summarization.Summarizer
import com.google.mlkit.genai.summarization.SummarizerOptions
import com.ondeviceaistudio.domain.model.SummarizationAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.guava.await

@Singleton
class MlKitSummarizationDataSource @Inject constructor(
    @ApplicationContext context: Context
) {

    private val summarizer: Summarizer

    init {
        val options = SummarizerOptions.builder(context)
            .setInputType(SummarizerOptions.InputType.ARTICLE)
            .setOutputType(SummarizerOptions.OutputType.ONE_BULLET)
            .setLanguage(SummarizerOptions.Language.ENGLISH)
            .build()

        summarizer = Summarization.getClient(options)
    }

    suspend fun checkAvailability(): SummarizationAvailability {
        return when (summarizer.checkFeatureStatus().await()) {
            FeatureStatus.AVAILABLE ->
                SummarizationAvailability.AVAILABLE

            FeatureStatus.DOWNLOADABLE ->
                SummarizationAvailability.DOWNLOADABLE

            FeatureStatus.DOWNLOADING ->
                SummarizationAvailability.DOWNLOADING

            FeatureStatus.UNAVAILABLE ->
                SummarizationAvailability.UNSUPPORTED

            else ->
                SummarizationAvailability.UNKNOWN
        }
    }

    suspend fun summarize(text: String): String {
        val request = SummarizationRequest.builder(text).build()

        return summarizer.runInference(request).await().summary
    }

    fun close() {
        summarizer.close()
    }
}
