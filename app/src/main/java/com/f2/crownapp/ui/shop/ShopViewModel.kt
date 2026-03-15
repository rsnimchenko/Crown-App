package com.f2.crownapp.ui.shop

import androidx.lifecycle.ViewModel
import com.f2.crownapp.data.GamePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
	private val gamePreferences: GamePreferences
) : ViewModel() {

	private val _currency = MutableStateFlow(gamePreferences.getCurrency())
	val currency: StateFlow<Int> = _currency.asStateFlow()

	private val _unlockedBackgrounds = MutableStateFlow(gamePreferences.getUnlockedBackgrounds())
	val unlockedBackgrounds: StateFlow<Set<Int>> = _unlockedBackgrounds.asStateFlow()

	val selectedBackgroundFlow: StateFlow<Int> = gamePreferences.selectedBackgroundFlow

	companion object {
		val BACKGROUND_PRICES = mapOf(
			1 to 0,
			2 to 100,
			3 to 200,
			4 to 400
		)
	}

	fun refreshData() {
		_currency.value = gamePreferences.getCurrency()
		_unlockedBackgrounds.value = gamePreferences.getUnlockedBackgrounds()
	}

	fun selectBackground(id: Int) {
		if (id in _unlockedBackgrounds.value) {
			gamePreferences.setSelectedBackground(id)
		}
	}

	fun buyBackground(id: Int) {
		val price = BACKGROUND_PRICES[id] ?: return
		val currentBalance = gamePreferences.getCurrency()

		if (currentBalance >= price && id !in _unlockedBackgrounds.value) {
			val newBalance = currentBalance - price
			gamePreferences.saveCurrency(newBalance)
			gamePreferences.unlockBackground(id)

			// Update local flows
			_currency.value = newBalance
			_unlockedBackgrounds.value = gamePreferences.getUnlockedBackgrounds()

			// Auto-select after purchase
			selectBackground(id)
		}
	}
}
