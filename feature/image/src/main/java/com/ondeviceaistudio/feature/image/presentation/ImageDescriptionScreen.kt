package com.ondeviceaistudio.feature.image.presentation

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ondeviceaistudio.domain.model.ImageDescriptionAvailability

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageDescriptionScreen(
    onBackClick: () -> Unit,
    viewModel: ImageDescriptionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val selectedImageBitmap = remember(uiState.selectedImageBytes) {
        uiState.selectedImageBytes?.let { bytes ->
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size
            )?.asImageBitmap()
        }
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val imageBytes = context.contentResolver
                    .openInputStream(uri)
                    ?.use { it.readBytes() }

                if (imageBytes == null || imageBytes.isEmpty()) {
                    viewModel.onIntent(
                        ImageDescriptionIntent.ImageSelectionFailed(
                            "Unable to read the selected image. Please try another image."
                        )
                    )
                } else {
                    viewModel.onIntent(
                        ImageDescriptionIntent.SelectImage(imageBytes)
                    )
                }
            } catch (exception: Exception) {
                viewModel.onIntent(
                    ImageDescriptionIntent.ImageSelectionFailed(
                        exception.message
                            ?: "Something went wrong while selecting the image."
                    )
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onIntent(
            ImageDescriptionIntent.CheckModelAvailability
        )
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ImageDescriptionEffect.NavigateBack -> onBackClick()
                is ImageDescriptionEffect.ShowMessage -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Image Description")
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
                text = "Understand images with on-device AI",
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Select an image from your device and let the AI model describe its contents.",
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
                            ImageDescriptionAvailability.AVAILABLE ->
                                "Model available"

                            ImageDescriptionAvailability.DOWNLOADABLE ->
                                "Model can be downloaded"

                            ImageDescriptionAvailability.DOWNLOADING ->
                                "Model is downloading"

                            ImageDescriptionAvailability.UNSUPPORTED ->
                                "This device does not support the model"

                            ImageDescriptionAvailability.UNKNOWN ->
                                "Checking model availability..."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                onClick = {
                    imagePickerLauncher.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select Image")
            }

            if (uiState.selectedImageBytes != null) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Image Selected",
                            style = MaterialTheme.typography.titleMedium
                        )

                        selectedImageBitmap?.let { bitmap ->
                            Image(
                                bitmap = bitmap,
                                contentDescription = "Selected image preview",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Text(
                            text = "Image size: ${uiState.selectedImageBytes!!.size / 1024} KB",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.onIntent(
                        ImageDescriptionIntent.DescribeImage
                    )
                },
                enabled = uiState.selectedImageBytes != null &&
                        uiState.selectedImageBytes!!.isNotEmpty() &&
                        !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Describe Image")
            }

            if (uiState.isLoading) {
                CircularProgressIndicator()
                Text("Generating image description...")
            }

            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (uiState.imageDescription.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "AI Description",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = uiState.imageDescription,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    viewModel.onIntent(
                        ImageDescriptionIntent.ClearImage
                    )
                },
                enabled = uiState.selectedImageBytes != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear Image")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
