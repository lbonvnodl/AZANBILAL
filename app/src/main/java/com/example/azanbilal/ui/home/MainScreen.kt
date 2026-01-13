package com.example.azanbilal.ui.home

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.azanbilal.navigation.AppNavGraph

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    AppNavGraph(navController = navController)
}
