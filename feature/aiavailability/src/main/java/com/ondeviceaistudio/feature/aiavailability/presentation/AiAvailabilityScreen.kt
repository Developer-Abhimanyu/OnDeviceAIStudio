package com.ondeviceaistudio.feature.aiavailability.presentation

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
import com.ondeviceaistudio.domain.model.AiFeatureAvailability
import com.ondeviceaistudio.domain.model.AiFeatureStatus
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun AiAvailabilityScreen(
    viewModel: AiAvailabilityViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    // Observe one-time MVI effects.
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AiAvailabilityEffect.NavigateBack -> onNavigateBack()

                is AiAvailabilityEffect.ShowMessage -> {
                    snackBarHostState.showSnackbar(effect.message)
                }
            }
        }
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onNavigateBack) {
                    Text("Back")
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "AI Availability",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = "Check which on-device AI capabilities are supported " +
                        "and ready on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Overall readiness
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
                        text = "Device AI Readiness",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = overallReadinessMessage(
                            statuses = uiState.featureStatuses,
                            isLoading = uiState.isLoading
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "${uiState.featureStatuses.count {
                            it.availability == AiFeatureAvailability.AVAILABLE
                        }} of 6 features currently available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Refresh availability
            Button(
                onClick = {
                    viewModel.onIntent(
                        AiAvailabilityIntent.CheckAvailability
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                Text("Refresh AI Availability")
            }

            // Loading indicator
            if (uiState.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.padding(6.dp))

                    Text("Checking AI capabilities...")
                }
            }

            // Last checked timestamp
            uiState.lastCheckedAt?.let { timestamp ->
                Text(
                    text = "Last checked: ${
                        SimpleDateFormat(
                            "dd MMM yyyy, hh:mm a",
                            java.util.Locale.ROOT
                        ).format(Date(timestamp))
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Error information
            uiState.errorMessage?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        TextButton(
                            onClick = {
                                viewModel.onIntent(
                                    AiAvailabilityIntent.RetryAvailabilityCheck
                                )
                            }
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }

            // Individual feature statuses
            Text(
                text = "Feature Availability",
                style = MaterialTheme.typography.titleLarge
            )

            uiState.featureStatuses.forEach { status ->
                AiFeatureStatusCard(status = status)
            }
        }
    }
}

@Composable
private fun AiFeatureStatusCard(
    status: AiFeatureStatus
) {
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
                text = status.feature.displayName,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = status.feature.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = availabilityLabel(status.availability),
                style = MaterialTheme.typography.labelLarge
            )

            status.message?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

private fun availabilityLabel(
    availability: AiFeatureAvailability
): String {
    return when (availability) {
        AiFeatureAvailability.AVAILABLE ->
            "Available – Ready to use"

        AiFeatureAvailability.DOWNLOADABLE ->
            "Downloadable – Model download required"

        AiFeatureAvailability.DOWNLOADING ->
            "Downloading – Model is being prepared"

        AiFeatureAvailability.UNSUPPORTED ->
            "Unsupported – Not supported on this device"

        AiFeatureAvailability.UNKNOWN ->
            "Unknown – Availability could not be determined"
    }
}

private fun overallReadinessMessage(
    statuses: List<AiFeatureStatus>,
    isLoading: Boolean
): String {
    if (isLoading && statuses.isEmpty()) {
        return "Checking device capabilities..."
    }

    if (statuses.isEmpty()) {
        return "No availability information yet."
    }

    val availableCount = statuses.count {
        it.availability == AiFeatureAvailability.AVAILABLE
    }

    return when {
        availableCount == statuses.size ->
            "All AI features are ready."

        availableCount > 0 ->
            "$availableCount AI features are ready to use."

        else ->
            "No AI features are currently confirmed as available."
    }
}
