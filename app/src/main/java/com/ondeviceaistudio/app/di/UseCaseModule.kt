package com.ondeviceaistudio.app.di

import com.ondeviceaistudio.domain.repository.ImageDescriptionRepository
import com.ondeviceaistudio.domain.repository.ProofreadingRepository
import com.ondeviceaistudio.domain.repository.RewritingRepository
import com.ondeviceaistudio.domain.repository.SavedAiResultRepository
import com.ondeviceaistudio.domain.repository.SpeechToTextRepository
import com.ondeviceaistudio.domain.repository.SummarizationRepository
import com.ondeviceaistudio.domain.repository.TranslationRepository
import com.ondeviceaistudio.domain.usecase.CheckImageDescriptionAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.CheckSpeechToTextAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.CheckSummarizationAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.CheckTranslationAvailabilityUseCase
import com.ondeviceaistudio.domain.usecase.DeleteAiResultUseCase
import com.ondeviceaistudio.domain.usecase.DescribeImageUseCase
import com.ondeviceaistudio.domain.usecase.DownloadTranslationModelUseCase
import com.ondeviceaistudio.domain.usecase.GetAiFeatureStatusesUseCase
import com.ondeviceaistudio.domain.usecase.GetAiResultByIdUseCase
import com.ondeviceaistudio.domain.usecase.GetAllAiResultsUseCase
import com.ondeviceaistudio.domain.usecase.GetFavoriteAiResultsUseCase
import com.ondeviceaistudio.domain.usecase.ProofreadTextUseCase
import com.ondeviceaistudio.domain.usecase.RewriteTextUseCase
import com.ondeviceaistudio.domain.usecase.SaveAiResultUseCase
import com.ondeviceaistudio.domain.usecase.StartSpeechToTextUseCase
import com.ondeviceaistudio.domain.usecase.SummarizeTextUseCase
import com.ondeviceaistudio.domain.usecase.TranslateTextUseCase
import com.ondeviceaistudio.domain.usecase.UpdateAiResultUseCase
import com.ondeviceaistudio.domain.usecase.UpdateFavoriteStatusUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideSaveAiResultUseCase(
        repository: SavedAiResultRepository
    ): SaveAiResultUseCase {
        return SaveAiResultUseCase(repository)
    }

    @Provides
    fun provideGetAllAiResultsUseCase(
        repository: SavedAiResultRepository
    ): GetAllAiResultsUseCase {
        return GetAllAiResultsUseCase(repository)
    }

    @Provides
    fun provideGetFavoriteAiResultsUseCase(
        repository: SavedAiResultRepository
    ): GetFavoriteAiResultsUseCase {
        return GetFavoriteAiResultsUseCase(repository)
    }

    @Provides
    fun provideDeleteAiResultUseCase(
        repository: SavedAiResultRepository
    ): DeleteAiResultUseCase {
        return DeleteAiResultUseCase(repository)
    }

    @Provides
    fun provideUpdateFavoriteStatusUseCase(
        repository: SavedAiResultRepository
    ): UpdateFavoriteStatusUseCase {
        return UpdateFavoriteStatusUseCase(repository)
    }

    @Provides
    fun provideGetAiResultByIdUseCase(
        repository: SavedAiResultRepository
    ): GetAiResultByIdUseCase {
        return GetAiResultByIdUseCase(repository)
    }

    @Provides
    fun provideCheckSummarizationAvailabilityUseCase(
        repository: SummarizationRepository
    ): CheckSummarizationAvailabilityUseCase {
        return CheckSummarizationAvailabilityUseCase(repository)
    }

    @Provides
    fun provideSummarizeTextUseCase(
        repository: SummarizationRepository
    ): SummarizeTextUseCase {
        return SummarizeTextUseCase(repository)
    }

    @Provides
    fun provideProofreadTextUseCase(
        repository: ProofreadingRepository
    ): ProofreadTextUseCase {
        return ProofreadTextUseCase(repository)
    }

    @Provides
    fun provideRewriteTextUseCase(
        repository: RewritingRepository
    ): RewriteTextUseCase = RewriteTextUseCase(repository)

    @Provides
    fun provideCheckImageDescriptionAvailabilityUseCase(
        repository: ImageDescriptionRepository
    ): CheckImageDescriptionAvailabilityUseCase =
        CheckImageDescriptionAvailabilityUseCase(repository)

    @Provides
    fun provideDescribeImageUseCase(
        repository: ImageDescriptionRepository
    ): DescribeImageUseCase = DescribeImageUseCase(repository)

    @Provides
    fun provideCheckSpeechToTextAvailabilityUseCase(
        repository: SpeechToTextRepository
    ): CheckSpeechToTextAvailabilityUseCase =
        CheckSpeechToTextAvailabilityUseCase(repository)

    @Provides
    fun provideStartSpeechToTextUseCase(
        repository: SpeechToTextRepository
    ): StartSpeechToTextUseCase =
        StartSpeechToTextUseCase(repository)

    @Provides
    fun provideCheckTranslationAvailabilityUseCase(
        repository: TranslationRepository
    ): CheckTranslationAvailabilityUseCase =
        CheckTranslationAvailabilityUseCase(repository)

    @Provides
    fun provideDownloadTranslationModelUseCase(
        repository: TranslationRepository
    ): DownloadTranslationModelUseCase =
        DownloadTranslationModelUseCase(repository)

    @Provides
    fun provideTranslateTextUseCase(
        repository: TranslationRepository
    ): TranslateTextUseCase =
        TranslateTextUseCase(repository)

    @Provides
    fun provideGetAiFeatureStatusesUseCase(
        summarizationRepository: SummarizationRepository,
        proofreadingRepository: ProofreadingRepository,
        rewritingRepository: RewritingRepository,
        imageDescriptionRepository: ImageDescriptionRepository,
        speechToTextRepository: SpeechToTextRepository,
        translationRepository: TranslationRepository
    ): GetAiFeatureStatusesUseCase =
        GetAiFeatureStatusesUseCase(
            summarizationRepository = summarizationRepository,
            proofreadingRepository = proofreadingRepository,
            rewritingRepository = rewritingRepository,
            imageDescriptionRepository = imageDescriptionRepository,
            speechToTextRepository = speechToTextRepository,
            translationRepository = translationRepository
        )

    @Provides
    fun provideUpdateAiResultUseCase(
        repository: SavedAiResultRepository
    ): UpdateAiResultUseCase =
        UpdateAiResultUseCase(repository)
}