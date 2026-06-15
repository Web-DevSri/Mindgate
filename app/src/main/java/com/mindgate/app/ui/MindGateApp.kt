package com.mindgate.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mindgate.app.ui.dashboard.DashboardScreen
import com.mindgate.app.ui.onboarding.VibeSelectionScreen
import com.mindgate.app.ui.onboarding.WelcomeScreen
import com.mindgate.app.ui.theme.MindGateTheme
import com.mindgate.app.ui.theme.VibeThemeViewModel

private object Routes {
    const val WELCOME = "welcome"
    const val VIBE_SELECT = "vibe_select"
    const val DASHBOARD = "dashboard"
}

/**
 * App root. Provides [MindGateTheme] from the persisted vibe (so the whole
 * tree re-skins on change) and routes based on onboarding completion.
 */
@Composable
fun MindGateApp(
    viewModel: VibeThemeViewModel = hiltViewModel()
) {
    val vibe by viewModel.selectedVibe.collectAsState()
    val onboardingComplete by viewModel.onboardingComplete.collectAsState()

    MindGateTheme(vibe = vibe) {
        // Wait until the persisted onboarding flag has loaded before deciding
        // the start destination, to avoid a flash of the wrong screen.
        val ready = onboardingComplete != null
        Box(Modifier.fillMaxSize()) {
            AnimatedVisibility(visible = ready, enter = fadeIn(), exit = fadeOut()) {
                if (ready) {
                    val navController = rememberNavController()
                    MindGateNavHost(
                        navController = navController,
                        startDestination = if (onboardingComplete == true)
                            Routes.DASHBOARD else Routes.WELCOME,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun MindGateNavHost(
    navController: NavHostController,
    startDestination: String,
    viewModel: VibeThemeViewModel
) {
    val vibe by viewModel.selectedVibe.collectAsState()

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onGetStarted = { navController.navigate(Routes.VIBE_SELECT) }
            )
        }
        composable(Routes.VIBE_SELECT) {
            VibeSelectionScreen(
                currentVibe = vibe,
                onVibeTapped = { viewModel.selectVibe(it) },
                onConfirm = { chosen ->
                    viewModel.completeOnboarding(chosen)
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                currentVibe = vibe,
                onSelectVibe = { viewModel.selectVibe(it) }
            )
        }
    }
}
