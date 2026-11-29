package com.ondeviceaistudio.data.repository

import com.ondeviceaistudio.data.source.TranslationDataSource
import com.ondeviceaistudio.domain.model.TranslationAvailability
import com.ondeviceaistudio.domain.repository.TranslationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranslationRepositoryImpl @Inject constructor(
    private val dataSource: TranslationDataSource
) : TranslationRepository {

    override suspend fun checkAvailability(
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationAvailability {
        return dataSource.checkAvailability(
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
    }

    override suspend fun downloadModel(
        sourceLanguage: String,
        targetLanguage: String
    ) {
        dataSource.downloadModel(
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
    }

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): String {
        return dataSource.translate(
            text = text,
            sourceLanguage = sourceLanguage,
            targetLanguage = targetLanguage
        )
    }
}