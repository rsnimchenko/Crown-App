package com.f2.crownapp.data

import android.content.Context
import android.media.MediaPlayer
import android.media.SoundPool
import com.f2.crownapp.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameAudioManager @Inject constructor(
	@ApplicationContext private val context: Context,
	private val gamePreferences: GamePreferences
) {

	private var mediaPlayer: MediaPlayer? = null
	private var soundPool: SoundPool? = null
	private var destroySoundId: Int = 0

	fun initAudio() {
		// Init SoundPool for SFX
		soundPool = SoundPool.Builder()
			.setMaxStreams(4)
			.build()
		destroySoundId = soundPool?.load(context, R.raw.destroy_combination, 1) ?: 0

		// Start music if enabled
		if (gamePreferences.isMusicEnabled()) {
			startMusic()
		}
	}

	fun startMusic() {
		if (mediaPlayer == null) {
			mediaPlayer = MediaPlayer.create(context, R.raw.ambient).apply {
				isLooping = true
				start()
			}
		} else if (mediaPlayer?.isPlaying == false) {
			mediaPlayer?.start()
		}
	}

	fun stopMusic() {
		mediaPlayer?.pause()
	}

	fun toggleMusic(): Boolean {
		val newState = !gamePreferences.isMusicEnabled()
		gamePreferences.setMusicEnabled(newState)
		if (newState) {
			startMusic()
		} else {
			stopMusic()
		}
		return newState
	}

	fun toggleSound(): Boolean {
		val newState = !gamePreferences.isSoundEnabled()
		gamePreferences.setSoundEnabled(newState)
		return newState
	}

	fun playDestroySound() {
		if (gamePreferences.isSoundEnabled()) {
			soundPool?.play(destroySoundId, 1f, 1f, 1, 0, 1f)
		}
	}

	fun pauseMusic() {
		mediaPlayer?.pause()
	}

	fun resumeMusic() {
		if (gamePreferences.isMusicEnabled()) {
			mediaPlayer?.start()
		}
	}

	fun release() {
		mediaPlayer?.release()
		mediaPlayer = null
		soundPool?.release()
		soundPool = null
	}
}
