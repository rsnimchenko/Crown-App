package com.f2.crownapp.ui.levels

import androidx.lifecycle.ViewModel
import com.f2.crownapp.data.GamePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class LevelInfo(
	val level: Int,
	val isUnlocked: Boolean,
	val score: Int,
	val requiredScore: Int
)

@HiltViewModel
class LevelsViewModel @Inject constructor(
	private val gamePreferences: GamePreferences
) : ViewModel() {

	private val _levels = MutableStateFlow<List<LevelInfo>>(emptyList())
	val levels: StateFlow<List<LevelInfo>> = _levels.asStateFlow()

	init {
		loadLevels()
	}

	fun loadLevels() {
		_levels.value = (1..GamePreferences.TOTAL_LEVELS).map { level ->
			LevelInfo(
				level = level,
				isUnlocked = gamePreferences.isLevelUnlocked(level),
				score = gamePreferences.getLevelScore(level),
				requiredScore = GamePreferences.REQUIRED_SCORES[level] ?: 0
			)
		}
	}
}
