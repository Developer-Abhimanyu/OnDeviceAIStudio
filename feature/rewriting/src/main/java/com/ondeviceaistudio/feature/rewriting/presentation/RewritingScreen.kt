package com.ondeviceaistudio.feature.rewriting.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ondeviceaistudio.domain.model.RewritingAvailability
import com.ondeviceaistudio.domain.model.RewritingStyle

@Composable
fun RewritingScreen(
    onNavigateBack: () -> Unit,
    viewModel: RewritingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                RewritingEffect.NavigateBack -> onNavigateBack()
                is RewritingEffect.ShowMessage ->
                    snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onIntent(RewritingIntent.CheckModelAvailability)
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "AI Rewriting",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Rewrite your text in different styles using on-device AI.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AvailabilityStatus(
                availability = uiState.availability
            )

            Text(
                text = "Original Text",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = uiState.inputText,
                onValueChange = {
                    viewModel.onIntent(
                        RewritingIntent.UpdateInputText(it)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Enter text you want to rewrite...")
                },
                minLines = 5,
                maxLines = 8,
                supportingText = {
                    Text("Input must be fewer than 256 tokens.")
                }
            )

            Text(
                text = "Choose Rewriting Style",
                style = MaterialTheme.typography.titleMedium
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RewritingStyle.entries) { style ->
                    FilterChip(
                        selected = uiState.selectedStyle == style,
                        onClick = {
                            viewModel.onIntent(
                                RewritingIntent.SelectStyle(style)
                            )
                        },
                        label = {
                            Text(style.displayName())
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.onIntent(RewritingIntent.RewriteText)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isLoading &&
                            uiState.inputText.isNotBlank()
                ) {
                    Text("Rewrite")
                }

                TextButton(
                    onClick = {
                        viewModel.onIntent(RewritingIntent.ClearInput)
                    },
                    enabled = !uiState.isLoading
                ) {
                    Text("Clear")
                }
            }

            if (uiState.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Rewriting your text...")
                }
            }

            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.rewrittenText.isNotBlank()) {
                Text(
                    text = "Rewritten Result",
                    style = MaterialTheme.typography.titleMedium
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = uiState.rewrittenText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AvailabilityStatus(
    availability: RewritingAvailability
) {
    val statusText = when (availability) {
        RewritingAvailability.AVAILABLE ->
            "On-device rewriting model is available."

        RewritingAvailability.DOWNLOADABLE ->
            "Rewriting model is available to download."

        RewritingAvailability.DOWNLOADING ->
            "Rewriting model is downloading."

        RewritingAvailability.UNSUPPORTED ->
            "On-device rewriting is not supported on this device."

        RewritingAvailability.UNKNOWN ->
            "Checking rewriting model availability..."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Text(
            text = statusText,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

private fun RewritingStyle.displayName(): String {
    return when (this) {
        RewritingStyle.ELABORATE -> "Elaborate"
        RewritingStyle.EMOJIFY -> "Emojify"
        RewritingStyle.SHORTEN -> "Shorten"
        RewritingStyle.FRIENDLY -> "Friendly"
        RewritingStyle.PROFESSIONAL -> "Professional"
        RewritingStyle.REPHRASE -> "Rephrase"
    }
}
