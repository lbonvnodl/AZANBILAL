package com.example.azanbilal.navigation

sealed class NavRoute(val route: String) {
    object Splash : NavRoute("splash")
    object Home : NavRoute("home")
    object Qibla : NavRoute("qibla")
    object Settings : NavRoute("settings")
    object Calendar : NavRoute("calendar")
    object Dua : NavRoute("dua")
    object Tasbih : NavRoute("tasbih")
}
