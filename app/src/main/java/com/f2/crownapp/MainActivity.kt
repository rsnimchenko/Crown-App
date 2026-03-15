package com.f2.crownapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowInsetsControllerCompat
import com.f2.crownapp.data.GameAudioManager
import com.f2.crownapp.data.GamePreferences
import com.f2.crownapp.navigation.AppNavHost
import com.f2.crownapp.ui.theme.CrownAppComposeTheme
import com.f2.crownapp.ui.theme.LocalBackgroundTheme
import com.f2.crownapp.ui.theme.getBackgroundDrawable
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

	@Inject
	lateinit var audioManager: GameAudioManager

	@Inject
	lateinit var gamePreferences: GamePreferences

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()

		WindowCompat.setDecorFitsSystemWindows(window, false)

		val controller = WindowInsetsControllerCompat(window, window.decorView)

		controller.hide(WindowInsetsCompat.Type.systemBars())

		controller.systemBarsBehavior =
			WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

		audioManager.initAudio()

		setContent {
			val bgId by gamePreferences.selectedBackgroundFlow.collectAsState()
			val bgResId = getBackgroundDrawable(bgId)
			CompositionLocalProvider(LocalBackgroundTheme provides bgResId) {
				CrownAppComposeTheme {
					AppNavHost()
				}
			}
		}
	}

	override fun onResume() {
		super.onResume()
		audioManager.resumeMusic()
	}

	override fun onPause() {
		super.onPause()
		audioManager.pauseMusic()
	}

	override fun onDestroy() {
		super.onDestroy()
		audioManager.release()
	}
}