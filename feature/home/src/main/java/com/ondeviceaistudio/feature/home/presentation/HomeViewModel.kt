package com.ondeviceaistudio.feature.home.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<HomeEffect>()
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LoadHome -> loadHome()

            HomeIntent.OpenEditor ->
                sendEffect(HomeEffect.NavigateToEditor)

            HomeIntent.OpenSummarization ->
                sendEffect(HomeEffect.NavigateToSummarization)

            HomeIntent.OpenProofreading ->
                sendEffect(HomeEffect.NavigateToProofreading)

            HomeIntent.OpenRewriting ->
                sendEffect(HomeEffect.NavigateToRewriting)

            HomeIntent.OpenImageDescription ->
                sendEffect(HomeEffect.NavigateToImageDescription)

            HomeIntent.OpenSpeechToText ->
                sendEffect(HomeEffect.NavigateToSpeechToText)

            HomeIntent.OpenTranslation ->
                sendEffect(HomeEffect.NavigateToTranslation)

            HomeIntent.OpenAiAvailability ->
                sendEffect(HomeEffect.NavigateToAiAvailability)
        }
    }

    private fun loadHome() {
        _uiState.update {
            it.copy(
                title = "OnDeviceAIStudio",
                subtitle = "Your AI tools, powered on-device",
                isLoading = false
            )
        }
    }

    private fun sendEffect(effect: HomeEffect) {
        _effect.trySend(effect)
    }
}
