package com.f2.crownapp.ui.menu

import androidx.lifecycle.ViewModel
import com.f2.crownapp.data.GamePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
	private val gamePreferences: GamePreferences
) : ViewModel() {

	private val _currency = MutableStateFlow(gamePreferences.getCurrency())
	val currency: StateFlow<Int> = _currency.asStateFlow()

	private val _bestScore = MutableStateFlow(gamePreferences.getBestScore())
	val bestScore: StateFlow<Int> = _bestScore.asStateFlow()

	private val _lastUnlockedLevel = MutableStateFlow(gamePreferences.getLastUnlockedLevel())
	val lastUnlockedLevel: StateFlow<Int> = _lastUnlockedLevel.asStateFlow()

	fun refreshData() {
		_currency.value = gamePreferences.getCurrency()
		_bestScore.value = gamePreferences.getBestScore()
		_lastUnlockedLevel.value = gamePreferences.getLastUnlockedLevel()
	}
}
