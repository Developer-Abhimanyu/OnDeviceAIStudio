package com.ondeviceaistudio.feature.proofreading.presentation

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
import com.ondeviceaistudio.domain.model.ProofreadingAvailability

@Composable
fun ProofreadingScreen(
    viewModel: ProofreadingViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProofreadingEffect.NavigateBack -> onNavigateBack()
                is ProofreadingEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.onIntent(
            ProofreadingIntent.CheckModelAvailability
        )
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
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
                    text = "AI Proofreading",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = "Improve grammar, spelling and punctuation " +
                        "directly on your device using ML Kit GenAI.",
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
                                ProofreadingIntent.CheckModelAvailability
                            )
                        },
                        enabled = !uiState.isLoading
                    ) {
                        Text("Check availability")
                    }
                }
            }

            // Input
            Text(
                text = "Enter your text",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = uiState.inputText,
                onValueChange = {
                    viewModel.onIntent(
                        ProofreadingIntent.UpdateInputText(it)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Enter text with grammar or spelling mistakes...")
                },
                minLines = 5,
                maxLines = 10,
                enabled = !uiState.isLoading
            )

            Text(
                text = "${uiState.inputText.length} characters",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "The ML Kit Proofreading API supports fewer than " +
                        "256 tokens per request. Character count is only " +
                        "an approximate guide.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = {
                        viewModel.onIntent(
                            ProofreadingIntent.ClearInput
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
                            ProofreadingIntent.ProofreadText
                        )
                    },
                    modifier = Modifier.weight(1f),
                    enabled = uiState.inputText.isNotBlank() &&
                            !uiState.isLoading
                ) {
                    Text("Proofread Text")
                }
            }

            // Loading
            if (uiState.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.padding(6.dp))

                    Text("Proofreading on-device...")
                }
            }

            // Error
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
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Corrected result
            if (uiState.correctedText.isNotBlank()) {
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
                            text = "Proofread Result",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = uiState.correctedText,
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
    availability: ProofreadingAvailability
): String {
    return when (availability) {
        ProofreadingAvailability.AVAILABLE ->
            "Available – on-device proofreading is ready."

        ProofreadingAvailability.DOWNLOADABLE ->
            "Downloadable – the required model can be downloaded."

        ProofreadingAvailability.DOWNLOADING ->
            "Downloading – the required model is being prepared."

        ProofreadingAvailability.UNSUPPORTED ->
            "Unsupported – this device cannot run on-device proofreading."

        ProofreadingAvailability.UNKNOWN ->
            "Checking or unable to determine model availability."
    }
}
