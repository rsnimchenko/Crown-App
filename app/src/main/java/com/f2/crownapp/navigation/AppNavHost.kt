package com.f2.crownapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.f2.crownapp.ui.game.GameScreen
import com.f2.crownapp.ui.levels.LevelsScreen
import com.f2.crownapp.ui.menu.MenuScreen
import com.f2.crownapp.ui.profile.ProfileScreen
import com.f2.crownapp.ui.settings.SettingsScreen
import com.f2.crownapp.ui.settings.WebViewScreen
import com.f2.crownapp.ui.shop.ShopScreen

fun NavController.safePopBackStack() {
	if (previousBackStackEntry != null) {
		popBackStack()
	}
}

@Composable
fun AppNavHost() {
	val navController = rememberNavController()

	NavHost(
		navController = navController,
		startDestination = Screen.Menu.route
	) {
		composable(Screen.Menu.route) {
			MenuScreen(
				onStartClick = { level ->
					navController.navigate("${Screen.Game.route}/$level")
				},
				onShopClick = { navController.navigate(Screen.Shop.route) },
				onSettingsClick = { navController.navigate(Screen.Settings.route) },
				onLevelsClick = { navController.navigate(Screen.Levels.route) },
				onProfileClick = { navController.navigate(Screen.Profile.route) }
			)
		}
		composable(Screen.Levels.route) {
			LevelsScreen(
				onHomeClick = { navController.safePopBackStack() },
				onSettingsClick = { navController.navigate(Screen.Settings.route) },
				onLevelClick = { level ->
					navController.navigate("${Screen.Game.route}/$level")
				}
			)
		}
		composable("${Screen.Game.route}/{level}") {
			GameScreen(
				onBackToMenu = {
					navController.popBackStack(Screen.Menu.route, inclusive = false)
				},
				onSettingsClick = {
					navController.navigate(Screen.Settings.route)
				}
			)
		}
		composable(Screen.Settings.route) {
			SettingsScreen(
				onHomeClick = { navController.safePopBackStack() },
				onPrivacyPolicyClick = {
					navController.navigate(Screen.PrivacyPolicy.route)
				}
			)
		}
		composable(Screen.PrivacyPolicy.route) {
			WebViewScreen(
				url = "https://www.google.com",
				onBackClick = { navController.safePopBackStack() }
			)
		}
		composable(Screen.Shop.route) {
			ShopScreen(
				onHomeClick = { navController.safePopBackStack() },
				onSettingsClick = { navController.navigate(Screen.Settings.route) }
			)
		}
		composable(Screen.Profile.route) {
			ProfileScreen(
				onHomeClick = { navController.safePopBackStack() },
				onSettingsClick = { navController.navigate(Screen.Settings.route) }
			)
		}
	}
}
