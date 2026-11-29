package com.ondeviceaistudio.data.di

import com.ondeviceaistudio.data.repository.ImageDescriptionRepositoryImpl
import com.ondeviceaistudio.data.repository.ProofreadingRepositoryImpl
import com.ondeviceaistudio.data.repository.RewritingRepositoryImpl
import com.ondeviceaistudio.data.repository.SavedAiResultRepositoryImpl
import com.ondeviceaistudio.data.repository.SpeechToTextRepositoryImpl
import com.ondeviceaistudio.data.repository.SummarizationRepositoryImpl
import com.ondeviceaistudio.data.repository.TranslationRepositoryImpl
import com.ondeviceaistudio.domain.repository.ImageDescriptionRepository
import com.ondeviceaistudio.domain.repository.ProofreadingRepository
import com.ondeviceaistudio.domain.repository.RewritingRepository
import com.ondeviceaistudio.domain.repository.SavedAiResultRepository
import com.ondeviceaistudio.domain.repository.SpeechToTextRepository
import com.ondeviceaistudio.domain.repository.SummarizationRepository
import com.ondeviceaistudio.domain.repository.TranslationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSavedAiResultRepository(
        implementation: SavedAiResultRepositoryImpl
    ): SavedAiResultRepository

    @Binds
    @Singleton
    abstract fun bindSummarizationRepository(
        implementation: SummarizationRepositoryImpl
    ): SummarizationRepository

    @Binds
    @Singleton
    abstract fun bindProofreadingRepository(
        implementation: ProofreadingRepositoryImpl
    ): ProofreadingRepository

    @Binds
    @Singleton
    abstract fun bindRewritingRepository(
        implementation: RewritingRepositoryImpl
    ): RewritingRepository

    @Binds
    @Singleton
    abstract fun bindImageDescriptionRepository(
        implementation: ImageDescriptionRepositoryImpl
    ): ImageDescriptionRepository

    @Binds
    @Singleton
    abstract fun bindSpeechToTextRepository(
        implementation: SpeechToTextRepositoryImpl
    ): SpeechToTextRepository

    @Binds
    @Singleton
    abstract fun bindTranslationRepository(
        implementation: TranslationRepositoryImpl
    ): TranslationRepository
}