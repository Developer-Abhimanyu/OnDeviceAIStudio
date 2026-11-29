package com.ondeviceaistudio.domain.usecase

import com.ondeviceaistudio.domain.model.AiFeature
import com.ondeviceaistudio.domain.model.AiFeatureAvailability
import com.ondeviceaistudio.domain.model.AiFeatureStatus
import com.ondeviceaistudio.domain.model.ImageDescriptionAvailability
import com.ondeviceaistudio.domain.model.ProofreadingAvailability
import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.SpeechToTextAvailability
import com.ondeviceaistudio.domain.model.SummarizationAvailability
import com.ondeviceaistudio.domain.model.TranslationAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle
import com.ondeviceaistudio.domain.repository.ImageDescriptionRepository
import com.ondeviceaistudio.domain.repository.ProofreadingRepository
import com.ondeviceaistudio.domain.repository.RewritingRepository
import com.ondeviceaistudio.domain.repository.SpeechToTextRepository
import com.ondeviceaistudio.domain.repository.SummarizationRepository
import com.ondeviceaistudio.domain.repository.TranslationRepository
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.CancellationException

class GetAiFeatureStatusesUseCase @Inject constructor(
    private val summarizationRepository: SummarizationRepository,
    private val proofreadingRepository: ProofreadingRepository,
    private val rewritingRepository: RewritingRepository,
    private val imageDescriptionRepository: ImageDescriptionRepository,
    private val speechToTextRepository: SpeechToTextRepository,
    private val translationRepository: TranslationRepository
) {

    suspend operator fun invoke(): List<AiFeatureStatus> =
        coroutineScope {

            val checks = listOf(
                async {
                    createStatus(AiFeature.SUMMARIZATION) {
                        summarizationRepository.checkAvailability()
                            .toAiFeatureAvailability()
                    }
                },

                async {
                    createStatus(AiFeature.PROOFREADING) {
                        proofreadingRepository.checkAvailability()
                            .toAiFeatureAvailability()
                    }
                },

                async {
                    createStatus(AiFeature.REWRITING) {
                        rewritingRepository.checkAvailability(
                            RewritingStyle.FRIENDLY
                        ).toAiFeatureAvailability()
                    }
                },

                async {
                    createStatus(AiFeature.IMAGE_DESCRIPTION) {
                        imageDescriptionRepository.checkAvailability()
                            .toAiFeatureAvailability()
                    }
                },

                async {
                    createStatus(AiFeature.SPEECH_TO_TEXT) {
                        speechToTextRepository.checkAvailability()
                            .toAiFeatureAvailability()
                    }
                },

                async {
                    createStatus(AiFeature.TRANSLATION) {
                        translationRepository.checkAvailability(
                            sourceLanguage = "en",
                            targetLanguage = "hi"
                        ).toAiFeatureAvailability()
                    }
                }
            )

            checks.awaitAll()
        }

    private suspend fun createStatus(
        feature: AiFeature,
        check: suspend () -> AiFeatureAvailability
    ): AiFeatureStatus {
        return try {
            AiFeatureStatus(
                feature = feature,
                availability = check()
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            AiFeatureStatus(
                feature = feature,
                availability = AiFeatureAvailability.UNKNOWN,
                message = exception.message
                    ?: "Unable to check availability."
            )
        }
    }
}

private fun SummarizationAvailability.toAiFeatureAvailability() =
    AiFeatureAvailability.valueOf(name)

private fun ProofreadingAvailability.toAiFeatureAvailability() =
    AiFeatureAvailability.valueOf(name)

private fun RewritingAvailability.toAiFeatureAvailability() =
    AiFeatureAvailability.valueOf(name)

private fun ImageDescriptionAvailability.toAiFeatureAvailability() =
    AiFeatureAvailability.valueOf(name)

private fun SpeechToTextAvailability.toAiFeatureAvailability() =
    AiFeatureAvailability.valueOf(name)

private fun TranslationAvailability.toAiFeatureAvailability() =
    AiFeatureAvailability.valueOf(name)