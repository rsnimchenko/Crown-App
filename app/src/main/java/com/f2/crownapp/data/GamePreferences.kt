package com.f2.crownapp.data

import android.content.SharedPreferences
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GamePreferences @Inject constructor(
	private val prefs: SharedPreferences
) {

	companion object {
		private const val KEY_CURRENCY = "currency"
		private const val KEY_BEST_SCORE = "best_score"
		private const val KEY_LEVEL_SCORE_PREFIX = "level_score_"
		private const val KEY_MUSIC_ENABLED = "music_enabled"
		private const val KEY_SOUND_ENABLED = "sound_enabled"
		private const val KEY_UNLOCKED_BGS = "unlocked_bgs"
		private const val KEY_SELECTED_BG = "selected_bg"
		private const val KEY_USERNAME = "username"
		private const val KEY_AVATAR_PATH = "avatar_path"

		const val TOTAL_LEVELS = 6

		val REQUIRED_SCORES = mapOf(
			1 to 300,
			2 to 400,
			3 to 550,
			4 to 600,
			5 to 750,
			6 to 950
		)
	}

	private val _selectedBackgroundFlow = kotlinx.coroutines.flow.MutableStateFlow(getSelectedBackground())
	val selectedBackgroundFlow: kotlinx.coroutines.flow.StateFlow<Int> = _selectedBackgroundFlow.asStateFlow()

	fun getCurrency(): Int = prefs.getInt(KEY_CURRENCY, 0)

	fun saveCurrency(value: Int) {
		prefs.edit().putInt(KEY_CURRENCY, value).apply()
	}

	fun getBestScore(): Int = prefs.getInt(KEY_BEST_SCORE, 0)

	fun saveBestScore(value: Int) {
		prefs.edit().putInt(KEY_BEST_SCORE, value).apply()
	}

	fun getLevelScore(level: Int): Int =
		prefs.getInt("$KEY_LEVEL_SCORE_PREFIX$level", 0)

	fun saveLevelScore(level: Int, score: Int) {
		prefs.edit().putInt("$KEY_LEVEL_SCORE_PREFIX$level", score).apply()
	}

	fun isLevelUnlocked(level: Int): Boolean {
		if (level == 1) return true
		val previousLevel = level - 1
		val previousScore = getLevelScore(previousLevel)
		val requiredScore = REQUIRED_SCORES[previousLevel] ?: return false
		return previousScore >= requiredScore
	}

	fun getLastUnlockedLevel(): Int {
		for (level in TOTAL_LEVELS downTo 1) {
			if (isLevelUnlocked(level)) return level
		}
		return 1
	}

	fun isMusicEnabled(): Boolean = prefs.getBoolean(KEY_MUSIC_ENABLED, true)

	fun setMusicEnabled(enabled: Boolean) {
		prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
	}

	fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

	fun setSoundEnabled(enabled: Boolean) {
		prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
	}

	fun getSelectedBackground(): Int = prefs.getInt(KEY_SELECTED_BG, 1)

	fun setSelectedBackground(id: Int) {
		prefs.edit().putInt(KEY_SELECTED_BG, id).apply()
		_selectedBackgroundFlow.value = id
	}

	fun getUnlockedBackgrounds(): Set<Int> {
		val set = prefs.getStringSet(KEY_UNLOCKED_BGS, null)
		return set?.mapNotNull { it.toIntOrNull() }?.toSet() ?: setOf(1)
	}

	fun unlockBackground(id: Int) {
		val current = getUnlockedBackgrounds().toMutableSet()
		current.add(id)
		prefs.edit().putStringSet(KEY_UNLOCKED_BGS, current.map { it.toString() }.toSet()).apply()
	}

	fun getUsername(): String = prefs.getString(KEY_USERNAME, "NAME") ?: "NAME"

	fun setUsername(name: String) {
		prefs.edit().putString(KEY_USERNAME, name).apply()
	}

	fun getAvatarPath(): String? = prefs.getString(KEY_AVATAR_PATH, null)

	fun setAvatarPath(path: String?) {
		prefs.edit().putString(KEY_AVATAR_PATH, path).apply()
	}

	fun deleteProgress() {
		prefs.edit()
			.putInt(KEY_CURRENCY, 0)
			.putInt(KEY_BEST_SCORE, 0)
			.putStringSet(KEY_UNLOCKED_BGS, setOf("1"))
			.putInt(KEY_SELECTED_BG, 1)
			.putString(KEY_USERNAME, "NAME")
			.putString(KEY_AVATAR_PATH, null)
			.apply()
		// Reset level scores
		val editor = prefs.edit()
		for (level in 1..TOTAL_LEVELS) {
			editor.putInt("$KEY_LEVEL_SCORE_PREFIX$level", 0)
		}
		editor.apply()
		_selectedBackgroundFlow.value = 1
	}
}
