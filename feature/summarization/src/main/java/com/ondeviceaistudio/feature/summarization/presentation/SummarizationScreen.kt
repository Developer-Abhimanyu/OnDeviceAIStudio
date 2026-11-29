package com.ondeviceaistudio.feature.summarization.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ondeviceaistudio.domain.model.SummarizationAvailability

@Composable
fun SummarizationScreen(
    viewModel: SummarizationViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    // Observe one-time MVI effects.
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SummarizationEffect.NavigateBack -> onNavigateBack()
                is SummarizationEffect.ShowMessage -> {
                    snackBarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    // Check on-device model availability when the screen opens.
    LaunchedEffect(viewModel) {
        viewModel.onIntent(
            SummarizationIntent.CheckModelAvailability
        )
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onNavigateBack) {
                    Text("Back")
                }

                Text(
                    text = "AI Summarization",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = "Summarize long articles directly on your device " +
                        "using ML Kit GenAI and Gemini Nano.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Model availability
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "On-device AI status",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = availabilityMessage(uiState.availability),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    TextButton(
                        onClick = {
                            viewModel.onIntent(
                                SummarizationIntent.CheckModelAvailability
                            )
                        },
                        enabled = !uiState.isLoading
                    ) {
                        Text("Check availability")
                    }
                }
            }

            // Article input
            Text(
                text = "Enter your article",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = uiState.inputText,
                onValueChange = {
                    viewModel.onIntent(
                        SummarizationIntent.UpdateInputText(it)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Paste or type an article here...")
                },
                minLines = 8,
                maxLines = 14,
                enabled = !uiState.isLoading
            )

            // Character counter
            Text(
                text = "${uiState.inputText.length} characters",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Clear and Generate actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = {
                        viewModel.onIntent(
                            SummarizationIntent.ClearInput
                        )
                    },
                    enabled = uiState.inputText.isNotBlank() &&
                            !uiState.isLoading
                ) {
                    Text("Clear")
                }

                Button(
                    onClick = {
                        viewModel.onIntent(
                            SummarizationIntent.GenerateSummary
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = uiState.inputText.length > 400 &&
                            !uiState.isLoading
                ) {
                    Text("Generate Summary")
                }
            }

            Text(
                text = "Enter more than 400 characters to enable summarization.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Loading indicator
            if (uiState.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.padding(6.dp))

                    Text("Processing on-device...")
                }
            }

            // Error or availability information
            uiState.errorMessage?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Generated summary
            if (uiState.summary.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Generated Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = uiState.summary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

private fun availabilityMessage(
    availability: SummarizationAvailability
): String {
    return when (availability) {
        SummarizationAvailability.AVAILABLE ->
            "Available – on-device AI is ready."

        SummarizationAvailability.DOWNLOADABLE ->
            "Downloadable – the required model can be downloaded."

        SummarizationAvailability.DOWNLOADING ->
            "Downloading – the required model is being prepared."

        SummarizationAvailability.UNSUPPORTED ->
            "Unsupported – this device cannot run on-device summarization."

        SummarizationAvailability.UNKNOWN ->
            "Checking or unable to determine model availability."
    }
}
