package com.ondeviceaistudio.feature.speech.presentation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.ondeviceaistudio.domain.model.SpeechToTextAvailability

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeechToTextScreen(
    onBackClick: () -> Unit,
    viewModel: SpeechToTextViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val microphonePermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                viewModel.onIntent(
                    SpeechToTextIntent.StartListening
                )
            } else {
                viewModel.onIntent(
                    SpeechToTextIntent.ClearText
                )
            }
        }

    LaunchedEffect(Unit) {
        viewModel.onIntent(
            SpeechToTextIntent.CheckAvailability
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SpeechToTextEffect.NavigateBack -> onBackClick()

                is SpeechToTextEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Speech-to-Text")
                },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Back")
                    }
                }
            )
        },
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
                text = "Convert your speech into text",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Speak naturally and let on-device AI recognize your words.",
                style = MaterialTheme.typography.bodyMedium
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Model Availability",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = when (uiState.availability) {
                            SpeechToTextAvailability.AVAILABLE ->
                                "On-device speech recognition available"

                            SpeechToTextAvailability.UNSUPPORTED ->
                                "On-device speech recognition is not supported"

                            SpeechToTextAvailability.UNKNOWN ->
                                "Checking availability..."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                onClick = {
                    val permissionGranted =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED

                    if (permissionGranted) {
                        viewModel.onIntent(
                            SpeechToTextIntent.StartListening
                        )
                    } else {
                        microphonePermissionLauncher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    }
                },
                enabled = !uiState.isListening &&
                        uiState.availability ==
                        SpeechToTextAvailability.AVAILABLE,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Listening")
            }

            if (uiState.isListening) {
                CircularProgressIndicator()
                Text("Listening... Speak now.")
            }

            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.recognizedText.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Recognized Text",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = uiState.recognizedText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    viewModel.onIntent(
                        SpeechToTextIntent.ClearText
                    )
                },
                enabled = uiState.recognizedText.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear Text")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
