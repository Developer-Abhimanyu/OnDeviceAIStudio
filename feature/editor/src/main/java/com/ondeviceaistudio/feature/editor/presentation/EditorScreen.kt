package com.ondeviceaistudio.feature.editor.presentation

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ondeviceaistudio.domain.model.RewritingStyle
import com.ondeviceaistudio.domain.model.SavedAiResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EditorScreen(
    viewModel: EditorViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    var editorValue by remember {
        mutableStateOf(
            TextFieldValue(text = uiState.content)
        )
    }

    // Synchronize editor when document content changes externally.
    LaunchedEffect(uiState.content) {
        if (editorValue.text != uiState.content) {
            editorValue = TextFieldValue(
                text = uiState.content
            )
        }
    }

    // Observe one-time MVI effects.
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                EditorEffect.NavigateBack -> onNavigateBack()

                is EditorEffect.ShowMessage -> {
                    snackBarHostState.showSnackbar(effect.message)
                }

                EditorEffect.NavigateToSummarization,
                EditorEffect.NavigateToProofreading,
                EditorEffect.NavigateToRewriting -> Unit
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
                    text = "AI Text Editor",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = "Create, edit and manage your documents.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Document Editor
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Document Editor",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Document title
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = {
                            viewModel.onIntent(
                                EditorIntent.UpdateTitle(it)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Document title")
                        },
                        placeholder = {
                            Text("Enter document title")
                        },
                        singleLine = true,
                        enabled = !uiState.isLoading && !uiState.isSaving
                    )

                    // Document content with selection support
                    OutlinedTextField(
                        value = editorValue,
                        onValueChange = { newValue ->
                            editorValue = newValue

                            viewModel.onIntent(
                                EditorIntent.UpdateContent(newValue.text)
                            )

                            val selectionStart = minOf(
                                newValue.selection.start,
                                newValue.selection.end
                            ).coerceIn(0, newValue.text.length)

                            val selectionEnd = maxOf(
                                newValue.selection.start,
                                newValue.selection.end
                            ).coerceIn(0, newValue.text.length)

                            val selectedText = newValue.text.substring(
                                selectionStart,
                                selectionEnd
                            )

                            viewModel.onIntent(
                                EditorIntent.UpdateSelectedText(selectedText)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Document content")
                        },
                        placeholder = {
                            Text("Start writing your document...")
                        },
                        minLines = 8,
                        maxLines = 16,
                        enabled = !uiState.isLoading && !uiState.isSaving
                    )

                    Text(
                        text = "${uiState.content.length} characters",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (uiState.selectedText.isNotBlank()) {
                        Text(
                            text = "${uiState.selectedText.length} characters selected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (uiState.hasUnsavedChanges) {
                        Text(
                            text = "You have unsaved changes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    // Proofreading action
                    Button(
                        onClick = {
                            viewModel.onIntent(
                                EditorIntent.ProofreadText
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.content.isNotBlank() &&
                                !uiState.isProofreading &&
                                !uiState.isSummarizing &&
                                !uiState.isRewriting &&
                                !uiState.isSaving &&
                                !uiState.isLoading
                    ) {
                        Text(
                            if (uiState.isProofreading) {
                                "Proofreading..."
                            } else {
                                "Proofread"
                            }
                        )
                    }

                    if (uiState.isProofreading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()

                            Text(
                                text = "Checking your text...",
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }

                    uiState.proofreadingError?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Summarization action
                    Button(
                        onClick = {
                            viewModel.onIntent(
                                EditorIntent.SummarizeText
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.content.length > 400 &&
                                !uiState.isSummarizing &&
                                !uiState.isProofreading &&
                                !uiState.isRewriting &&
                                !uiState.isSaving &&
                                !uiState.isLoading
                    ) {
                        Text(
                            if (uiState.isSummarizing) {
                                "Summarizing..."
                            } else {
                                "Summarize"
                            }
                        )
                    }

                    if (uiState.isSummarizing) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()

                            Text(
                                text = "Generating your summary...",
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }

                    uiState.summarizationError?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Rewriting style selector
                    Text(
                        text = "Rewriting Style",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Choose how you want your text to be rewritten.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedRewritingStyle ==
                                        RewritingStyle.FRIENDLY,
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.SelectRewritingStyle(
                                            RewritingStyle.FRIENDLY
                                        )
                                    )
                                },
                                label = {
                                    Text("Friendly")
                                },
                                enabled = !uiState.isRewriting
                            )

                            FilterChip(
                                selected = uiState.selectedRewritingStyle ==
                                        RewritingStyle.PROFESSIONAL,
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.SelectRewritingStyle(
                                            RewritingStyle.PROFESSIONAL
                                        )
                                    )
                                },
                                label = {
                                    Text("Professional")
                                },
                                enabled = !uiState.isRewriting
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedRewritingStyle ==
                                        RewritingStyle.SHORTEN,
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.SelectRewritingStyle(
                                            RewritingStyle.SHORTEN
                                        )
                                    )
                                },
                                label = {
                                    Text("Shorten")
                                },
                                enabled = !uiState.isRewriting
                            )

                            FilterChip(
                                selected = uiState.selectedRewritingStyle ==
                                        RewritingStyle.ELABORATE,
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.SelectRewritingStyle(
                                            RewritingStyle.ELABORATE
                                        )
                                    )
                                },
                                label = {
                                    Text("Elaborate")
                                },
                                enabled = !uiState.isRewriting
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedRewritingStyle ==
                                        RewritingStyle.EMOJIFY,
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.SelectRewritingStyle(
                                            RewritingStyle.EMOJIFY
                                        )
                                    )
                                },
                                label = {
                                    Text("Emojify")
                                },
                                enabled = !uiState.isRewriting
                            )

                            FilterChip(
                                selected = uiState.selectedRewritingStyle ==
                                        RewritingStyle.REPHRASE,
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.SelectRewritingStyle(
                                            RewritingStyle.REPHRASE
                                        )
                                    )
                                },
                                label = {
                                    Text("Rephrase")
                                },
                                enabled = !uiState.isRewriting
                            )
                        }
                    }

                    // Rewrite action
                    Button(
                        onClick = {
                            viewModel.onIntent(
                                EditorIntent.RewriteText
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = (uiState.content.isNotBlank() ||
                                uiState.selectedText.isNotBlank()) &&
                                !uiState.isRewriting &&
                                !uiState.isProofreading &&
                                !uiState.isSummarizing &&
                                !uiState.isSaving &&
                                !uiState.isLoading
                    ) {
                        Text(
                            if (uiState.isRewriting) {
                                "Rewriting..."
                            } else {
                                "Rewrite Text"
                            }
                        )
                    }

                    if (uiState.isRewriting) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()

                            Text(
                                text = "Rewriting your text...",
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }

                    uiState.rewritingError?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Save and New Document actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = {
                                viewModel.onIntent(
                                    EditorIntent.CreateNewDocument
                                )
                            },
                            enabled = !uiState.isSaving &&
                                    !uiState.isLoading &&
                                    !uiState.isProofreading &&
                                    !uiState.isSummarizing &&
                                    !uiState.isRewriting
                        ) {
                            Text("New")
                        }

                        Button(
                            onClick = {
                                viewModel.onIntent(
                                    EditorIntent.SaveDocument
                                )
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !uiState.isSaving &&
                                    !uiState.isLoading &&
                                    !uiState.isProofreading &&
                                    !uiState.isSummarizing &&
                                    !uiState.isRewriting
                        ) {
                            Text(
                                if (uiState.isSaving) {
                                    "Saving..."
                                } else {
                                    "Save Document"
                                }
                            )
                        }
                    }

                    if (uiState.isLoading || uiState.isSaving) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()

                            Text(
                                text = if (uiState.isSaving) {
                                    "Saving document..."
                                } else {
                                    "Loading document..."
                                },
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }

                    uiState.errorMessage?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Proofreading Result Preview
            if (uiState.proofreadingResult.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Proofreading Result",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Text(
                            text = uiState.proofreadingResult,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Text(
                            text = "Review the corrected text before applying it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.DismissProofreadingResult
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Dismiss")
                            }

                            Button(
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.ApplyProofreadingResult
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Apply")
                            }
                        }
                    }
                }
            }

            // Summarization Result Preview
            if (uiState.summarizationResult.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Summarization Result",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )

                        Text(
                            text = uiState.summarizationResult,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )

                        Text(
                            text = "Review the summary before applying it. " +
                                    "Your original content will not change until you apply it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.DismissSummarizationResult
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Dismiss")
                            }

                            Button(
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.ApplySummarizationResult
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Apply")
                            }
                        }
                    }
                }
            }

            // Rewriting Result Preview
            if (uiState.rewritingResult.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Rewriting Result",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = uiState.rewritingResult,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "Review the rewritten text before applying it. " +
                                    "Your original content will not change until you apply it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.DismissRewritingResult
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Dismiss")
                            }

                            Button(
                                onClick = {
                                    viewModel.onIntent(
                                        EditorIntent.ApplyRewritingResult
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Apply")
                            }
                        }
                    }
                }
            }

            // Saved Documents
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Documents",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${uiState.savedDocuments.size} documents",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.savedDocuments.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = "No saved documents yet. Create your first document!",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                uiState.savedDocuments.forEach { document ->
                    SavedDocumentCard(
                        document = document,
                        onOpen = {
                            viewModel.onIntent(
                                EditorIntent.OpenDocument(document.id)
                            )
                        },
                        onDelete = {
                            viewModel.onIntent(
                                EditorIntent.DeleteDocument(document.id)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedDocumentCard(
    document: SavedAiResult,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = document.inputText,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = document.outputText.take(120),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Created: ${
                    SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        Locale.ROOT
                    ).format(Date(document.createdAt))
                }",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDelete) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(onClick = onOpen) {
                    Text("Open")
                }
            }
        }
    }
}
