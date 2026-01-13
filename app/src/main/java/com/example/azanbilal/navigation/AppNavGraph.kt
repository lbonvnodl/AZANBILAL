package com.example.azanbilal.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.azanbilal.ui.home.HomeUiState
import com.example.azanbilal.ui.home.HomeViewModel
import com.example.azanbilal.ui.home.HomeScreen
import com.example.azanbilal.ui.screens.SplashScreen
import com.example.azanbilal.ui.screens.QiblaScreen
import com.example.azanbilal.ui.screens.SettingsScreen
import com.example.azanbilal.ui.screens.TasbihScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavRoute.Splash.route,
        modifier = modifier
    ) {
        // 1. شاشة البداية (تعتمد على مؤقت داخلي الآن)
        composable(NavRoute.Splash.route) {
            SplashScreen(navController = navController)
        }

        // 2. الصفحة الرئيسية
        composable(NavRoute.Home.route) {
            val homeViewModel: HomeViewModel = viewModel()
            val uiState: HomeUiState by homeViewModel.homeUiState.collectAsStateWithLifecycle()

            HomeScreen(
                state = uiState,
                onRetry = { homeViewModel.startLocationAndPrayers() },
                onNavigate = { route -> 
                    navController.navigate(route.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(NavRoute.Qibla.route) { QiblaScreen() }
        composable(NavRoute.Settings.route) { SettingsScreen() }
        composable(NavRoute.Tasbih.route) { TasbihScreen() }
        
        composable(NavRoute.Calendar.route) { SettingsScreen() }
        composable(NavRoute.Dua.route) { SettingsScreen() }
    }
}
