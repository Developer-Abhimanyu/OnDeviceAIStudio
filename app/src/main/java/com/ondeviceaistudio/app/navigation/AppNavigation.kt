package com.ondeviceaistudio.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ondeviceaistudio.feature.aiavailability.presentation.AiAvailabilityScreen
import com.ondeviceaistudio.feature.editor.presentation.EditorScreen
import com.ondeviceaistudio.feature.home.presentation.HomeEffect
import com.ondeviceaistudio.feature.home.presentation.HomeScreen
import com.ondeviceaistudio.feature.image.presentation.ImageDescriptionScreen
import com.ondeviceaistudio.feature.proofreading.presentation.ProofreadingScreen
import com.ondeviceaistudio.feature.rewriting.presentation.RewritingScreen
import com.ondeviceaistudio.feature.speech.presentation.SpeechToTextScreen
import com.ondeviceaistudio.feature.summarization.presentation.SummarizationScreen
import com.ondeviceaistudio.feature.translation.presentation.TranslationScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME,
        modifier = modifier
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                onNavigate = { effect ->
                    navigateToFeature(navController, effect)
                }
            )
        }

        composable(AppRoutes.EDITOR) {
            EditorScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.SUMMARIZATION) {
            SummarizationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.PROOFREADING) {
            ProofreadingScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.REWRITING) {
            RewritingScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.IMAGE_DESCRIPTION) {
            ImageDescriptionScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.SPEECH_TO_TEXT) {
            SpeechToTextScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.TRANSLATION) {
            TranslationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.AI_AVAILABILITY) {
            AiAvailabilityScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

private fun navigateToFeature(
    navController: NavHostController,
    effect: HomeEffect
) {
    val route = when (effect) {
        HomeEffect.NavigateToEditor ->
            AppRoutes.EDITOR

        HomeEffect.NavigateToSummarization ->
            AppRoutes.SUMMARIZATION

        HomeEffect.NavigateToProofreading ->
            AppRoutes.PROOFREADING

        HomeEffect.NavigateToRewriting ->
            AppRoutes.REWRITING

        HomeEffect.NavigateToImageDescription ->
            AppRoutes.IMAGE_DESCRIPTION

        HomeEffect.NavigateToSpeechToText ->
            AppRoutes.SPEECH_TO_TEXT

        HomeEffect.NavigateToTranslation ->
            AppRoutes.TRANSLATION

        HomeEffect.NavigateToAiAvailability ->
            AppRoutes.AI_AVAILABILITY
    }

    navController.navigate(route)
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "$title Screen")
    }
}
