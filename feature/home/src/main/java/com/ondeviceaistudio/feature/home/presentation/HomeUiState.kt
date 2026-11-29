package com.ondeviceaistudio.feature.home.presentation

data class HomeUiState(
    val title: String = "OnDeviceAIStudio",
    val subtitle: String = "Your AI tools, powered on-device",
    val isLoading: Boolean = false
)