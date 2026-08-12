package com.berkmoon.love

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.berkmoon.love.ui.anniversary.EditAnniversaryScreen
import com.berkmoon.love.ui.background.BackgroundScreen
import com.berkmoon.love.ui.home.HomeScreen
import com.berkmoon.love.ui.navigation.Routes
import com.berkmoon.love.ui.onboarding.OnboardingScreen
import com.berkmoon.love.ui.onboarding.OnboardingViewModel
import com.berkmoon.love.ui.settings.SettingsScreen
import com.berkmoon.love.ui.settings.WidgetGuideScreen
import com.berkmoon.love.ui.theme.LoveTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoveTheme {
                LoveNavHost()
            }
        }
    }
}

@Composable
private fun LoveNavHost(
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    val onboardingShown by onboardingViewModel.onboardingShown.collectAsStateWithLifecycle(initialValue = null)
    val navController = rememberNavController()

    if (onboardingShown == null) return

    val start = if (onboardingShown == true) Routes.HOME else Routes.ONBOARDING

    NavHost(
        navController = navController,
        startDestination = start,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinished = {
                    onboardingViewModel.complete()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onAdd = { navController.navigate(Routes.edit()) },
                onEdit = { id -> navController.navigate(Routes.edit(id)) },
                onBackground = { navController.navigate(Routes.BACKGROUND) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { entry ->
            val id = entry.arguments?.getLong("id")?.takeIf { it >= 0 }
            EditAnniversaryScreen(
                anniversaryId = id,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.BACKGROUND) {
            BackgroundScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onBackground = { navController.navigate(Routes.BACKGROUND) },
                onWidgetGuide = { navController.navigate(Routes.WIDGET_GUIDE) }
            )
        }
        composable(Routes.WIDGET_GUIDE) {
            WidgetGuideScreen(onBack = { navController.popBackStack() })
        }
    }
}
