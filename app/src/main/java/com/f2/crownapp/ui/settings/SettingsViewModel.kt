package com.f2.crownapp.ui.settings

import androidx.lifecycle.ViewModel
import com.f2.crownapp.data.GameAudioManager
import com.f2.crownapp.data.GamePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
	private val gamePreferences: GamePreferences,
	private val audioManager: GameAudioManager
) : ViewModel() {

	private val _musicEnabled = MutableStateFlow(gamePreferences.isMusicEnabled())
	val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

	private val _soundEnabled = MutableStateFlow(gamePreferences.isSoundEnabled())
	val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

	fun toggleMusic() {
		_musicEnabled.value = audioManager.toggleMusic()
	}

	fun toggleSound() {
		_soundEnabled.value = audioManager.toggleSound()
	}
}
