package com.ondeviceaistudio.feature.translation.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ondeviceaistudio.domain.model.TranslationAvailability

private data class TranslationLanguage(
    val code: String,
    val name: String
)

private val translationLanguages = listOf(
    TranslationLanguage("en", "English"),
    TranslationLanguage("hi", "Hindi"),
    TranslationLanguage("bn", "Bengali"),
    TranslationLanguage("ta", "Tamil"),
    TranslationLanguage("te", "Telugu"),
    TranslationLanguage("kn", "Kannada"),
    TranslationLanguage("mr", "Marathi"),
    TranslationLanguage("es", "Spanish"),
    TranslationLanguage("fr", "French"),
    TranslationLanguage("de", "German"),
    TranslationLanguage("it", "Italian"),
    TranslationLanguage("pt", "Portuguese"),
    TranslationLanguage("ru", "Russian"),
    TranslationLanguage("ja", "Japanese"),
    TranslationLanguage("ko", "Korean"),
    TranslationLanguage("zh", "Chinese"),
    TranslationLanguage("ar", "Arabic")
)

private enum class LanguageMenu {
    SOURCE,
    TARGET
}

@Composable
fun TranslationScreen(
    onNavigateBack: () -> Unit,
    viewModel: TranslationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TranslationEffect.NavigateBack -> onNavigateBack()

                is TranslationEffect.ShowMessage ->
                    snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onIntent(TranslationIntent.CheckAvailability)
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

            TextButton(onClick = onNavigateBack) {
                Text("Back")
            }

            Text(
                text = "AI Translation",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Translate text between languages using on-device AI.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TranslationAvailabilityStatus(
                availability = uiState.availability,
                isChecking = uiState.isCheckingAvailability
            )

            Text(
                text = "Select Languages",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageSelector(
                    label = "From",
                    selectedCode = uiState.sourceLanguage,
                    languages = translationLanguages,
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isTranslating &&
                            !uiState.isDownloadingModel
                ) {
                    viewModel.onIntent(
                        TranslationIntent.SourceLanguageChanged(it)
                    )
                }

                LanguageSelector(
                    label = "To",
                    selectedCode = uiState.targetLanguage,
                    languages = translationLanguages,
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isTranslating &&
                            !uiState.isDownloadingModel
                ) {
                    viewModel.onIntent(
                        TranslationIntent.TargetLanguageChanged(it)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        viewModel.onIntent(
                            TranslationIntent.SwapLanguages
                        )
                    },
                    enabled = !uiState.isTranslating &&
                            !uiState.isDownloadingModel
                ) {
                    Text("Swap Languages")
                }
            }

            Text(
                text = "Enter Text",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = uiState.inputText,
                onValueChange = {
                    viewModel.onIntent(
                        TranslationIntent.InputTextChanged(it)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Enter text you want to translate...")
                },
                minLines = 5,
                maxLines = 8,
                enabled = !uiState.isTranslating
            )

            if (
                uiState.availability == TranslationAvailability.DOWNLOADABLE ||
                uiState.availability == TranslationAvailability.UNKNOWN
            ) {
                Button(
                    onClick = {
                        if (
                            uiState.availability ==
                            TranslationAvailability.UNKNOWN
                        ) {
                            viewModel.onIntent(
                                TranslationIntent.CheckAvailability
                            )
                        } else {
                            viewModel.onIntent(
                                TranslationIntent.DownloadModel
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isCheckingAvailability &&
                            !uiState.isDownloadingModel
                ) {
                    Text(
                        if (
                            uiState.availability ==
                            TranslationAvailability.UNKNOWN
                        ) {
                            "Check Model Availability"
                        } else {
                            "Download Translation Model"
                        }
                    )
                }
            }

            if (uiState.isDownloadingModel) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.width(12.dp))

                    Text("Downloading translation model...")
                }
            }

            Button(
                onClick = {
                    viewModel.onIntent(
                        TranslationIntent.TranslateText
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.availability ==
                        TranslationAvailability.AVAILABLE &&
                        !uiState.isTranslating &&
                        !uiState.isDownloadingModel &&
                        uiState.inputText.isNotBlank()
            ) {
                Text("Translate")
            }

            if (uiState.isTranslating) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()

                    Spacer(modifier = Modifier.width(12.dp))

                    Text("Translating your text...")
                }
            }

            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.translatedText.isNotBlank()) {
                Text(
                    text = "Translated Result",
                    style = MaterialTheme.typography.titleMedium
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = uiState.translatedText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            TextButton(
                onClick = {
                    viewModel.onIntent(
                        TranslationIntent.ClearText
                    )
                },
                enabled = !uiState.isTranslating
            ) {
                Text("Clear")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun LanguageSelector(
    label: String,
    selectedCode: String,
    languages: List<TranslationLanguage>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onLanguageSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedLanguage = languages.firstOrNull {
        it.code == selectedCode
    }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedLanguage?.name ?: selectedCode,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(label)
            },
            readOnly = true,
            enabled = enabled,
            singleLine = true
        )

        Box(
            modifier = Modifier
                .matchParentSize()
        ) {
            TextButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxSize(),
                enabled = enabled
            ) {
                Text("")
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            languages.forEach { language ->
                DropdownMenuItem(
                    text = {
                        Text(language.name)
                    },
                    onClick = {
                        expanded = false
                        onLanguageSelected(language.code)
                    }
                )
            }
        }
    }
}

@Composable
private fun TranslationAvailabilityStatus(
    availability: TranslationAvailability,
    isChecking: Boolean
) {
    val statusText = when {
        isChecking ->
            "Checking translation model availability..."

        else -> when (availability) {
            TranslationAvailability.AVAILABLE ->
                "Translation models are available on this device."

            TranslationAvailability.DOWNLOADABLE ->
                "Translation models need to be downloaded."

            TranslationAvailability.DOWNLOADING ->
                "Translation models are downloading."

            TranslationAvailability.UNSUPPORTED ->
                "Translation is not supported on this device."

            TranslationAvailability.UNKNOWN ->
                "Translation model availability is unknown."
        }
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