package com.ondeviceaistudio.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ondeviceaistudio.core.designsystem.components.AiFeatureCard

private data class HomeFeature(
    val title: String,
    val description: String,
    val icon: String,
    val intent: HomeIntent
)

private val homeFeatures = listOf(
    HomeFeature(
        "AI Text Editor",
        "Create, edit, and manage your saved documents",
        "📄",
        HomeIntent.OpenEditor
    ),
    HomeFeature(
        "Summarization",
        "Create concise summaries from long text",
        "📝",
        HomeIntent.OpenSummarization
    ),
    HomeFeature(
        "Proofreading",
        "Correct grammar and spelling",
        "✍️",
        HomeIntent.OpenProofreading
    ),
    HomeFeature(
        "Rewriting",
        "Improve clarity and writing style",
        "🔄",
        HomeIntent.OpenRewriting
    ),
    HomeFeature(
        "Image Description",
        "Understand images using AI",
        "🖼️",
        HomeIntent.OpenImageDescription
    ),
    HomeFeature(
        "Speech-to-Text",
        "Convert speech into written text",
        "🎙️",
        HomeIntent.OpenSpeechToText
    ),
    HomeFeature(
        "Translation",
        "Translate text between languages",
        "🌐",
        HomeIntent.OpenTranslation
    ),
    HomeFeature(
        "AI Availability",
        "Check on-device AI support",
        "📱",
        HomeIntent.OpenAiAvailability
    )
)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigate: (HomeEffect) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onIntent(HomeIntent.LoadHome)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            onNavigate(effect)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = uiState.title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 24.dp)
        )

        Text(
            text = uiState.subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(homeFeatures) { feature ->
                AiFeatureCard(
                    title = feature.title,
                    description = feature.description,
                    icon = feature.icon,
                    onClick = {
                        viewModel.onIntent(feature.intent)
                    }
                )
            }
        }
    }
}
