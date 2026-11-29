package com.ondeviceaistudio.data.source

import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.ondeviceaistudio.domain.model.TranslationAvailability
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranslationDataSource @Inject constructor() {

    private val modelManager = RemoteModelManager.getInstance()

    private fun createTranslator(
        sourceLanguage: String,
        targetLanguage: String
    ) = Translation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(sourceLanguage)
            .setTargetLanguage(targetLanguage)
            .build()
    )

    private fun validateLanguages(
        sourceLanguage: String,
        targetLanguage: String
    ) {
        require(
            TranslateLanguage.fromLanguageTag(sourceLanguage) == sourceLanguage
        ) {
            "Unsupported source language: $sourceLanguage"
        }

        require(
            TranslateLanguage.fromLanguageTag(targetLanguage) == targetLanguage
        ) {
            "Unsupported target language: $targetLanguage"
        }

        require(sourceLanguage != targetLanguage) {
            "Source and target languages must be different."
        }
    }

    suspend fun checkAvailability(
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationAvailability {
        validateLanguages(sourceLanguage, targetLanguage)

        val sourceAvailable = isLanguageModelDownloaded(sourceLanguage)
        val targetAvailable = isLanguageModelDownloaded(targetLanguage)

        return if (sourceAvailable && targetAvailable) {
            TranslationAvailability.AVAILABLE
        } else {
            TranslationAvailability.DOWNLOADABLE
        }
    }

    private suspend fun isLanguageModelDownloaded(
        language: String
    ): Boolean {
        // English is the built-in base language.
        if (language == TranslateLanguage.ENGLISH) {
            return true
        }

        val model = TranslateRemoteModel.Builder(language).build()

        return modelManager.isModelDownloaded(model).await()
    }

    suspend fun downloadModel(
        sourceLanguage: String,
        targetLanguage: String
    ) {
        validateLanguages(sourceLanguage, targetLanguage)

        val translator = createTranslator(
            sourceLanguage,
            targetLanguage
        )

        try {
            translator.downloadModelIfNeeded(
                DownloadConditions.Builder().build()
            ).await()
        } finally {
            translator.close()
        }
    }

    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): String {
        require(text.isNotBlank()) {
            "Text cannot be empty."
        }

        validateLanguages(sourceLanguage, targetLanguage)

        val translator = createTranslator(
            sourceLanguage,
            targetLanguage
        )

        return try {
            translator.translate(text).await()
        } finally {
            translator.close()
        }
    }
}