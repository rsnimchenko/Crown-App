package com.f2.crownapp.navigation

sealed class Screen(val route: String) {
	data object Menu : Screen("menu")
	data object Levels : Screen("levels")
	data object Game : Screen("game")
	data object Shop : Screen("shop")
	data object Settings : Screen("settings")
	data object Profile : Screen("profile")
	data object PrivacyPolicy : Screen("privacy_policy")
}
