package com.f2.crownapp.ui.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f2.crownapp.R
import com.f2.crownapp.data.GameAudioManager
import com.f2.crownapp.data.GamePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

data class ChipCell(
	val type: Int, // 1-6
	val id: Long = Random.nextLong()
)

data class GameUiState(
	val grid: List<List<ChipCell>> = emptyList(),
	val columns: Int = 7,
	val rows: Int = 3,
	val level: Int = 1,
	val score: Int = 0,
	val currency: Int = 0,
	val timeLeftSeconds: Int = 60,
	val isGameOver: Boolean = false,
	val isPaused: Boolean = false
)

@HiltViewModel
class GameViewModel @Inject constructor(
	private val gamePreferences: GamePreferences,
	private val audioManager: GameAudioManager,
	savedStateHandle: SavedStateHandle
) : ViewModel() {

	private val level: Int = savedStateHandle.get<String>("level")?.toIntOrNull() ?: 1

	private val columns = 7
	private val rows = 3 + (level - 1)

	private val _uiState = MutableStateFlow(GameUiState())
	val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

	private var timerJob: Job? = null

	companion object {
		val CHIP_DRAWABLES = mapOf(
			1 to R.drawable.img_game_1,
			2 to R.drawable.img_game_2,
			3 to R.drawable.img_game_3,
			4 to R.drawable.img_game_4,
			5 to R.drawable.img_game_5,
			6 to R.drawable.img_game_6
		)
		private const val POINTS_PER_CHIP = 5
		private const val GAME_DURATION_SECONDS = 60
	}

	init {
		startGame()
	}

	private fun startGame() {
		val grid = generateGrid()
		_uiState.value = GameUiState(
			grid = grid,
			columns = columns,
			rows = rows,
			level = level,
			score = 0,
			currency = gamePreferences.getCurrency(),
			timeLeftSeconds = GAME_DURATION_SECONDS,
			isGameOver = false,
			isPaused = false
		)
		startTimer()
	}

	fun restartGame() {
		timerJob?.cancel()
		startGame()
	}

	private fun generateGrid(): List<List<ChipCell>> {
		var grid: List<List<ChipCell>>
		do {
			grid = List(rows) {
				List(columns) {
					ChipCell(type = Random.nextInt(1, 7))
				}
			}
		} while (!hasAnySequence(grid))
		return grid
	}

	private fun startTimer() {
		timerJob?.cancel()
		timerJob = viewModelScope.launch {
			while (_uiState.value.timeLeftSeconds > 0 && !_uiState.value.isGameOver) {
				delay(1000L)
				val current = _uiState.value
				if (current.isGameOver || current.isPaused) {
					if (current.isPaused) {
						// Wait until unpaused
						while (_uiState.value.isPaused && !_uiState.value.isGameOver) {
							delay(100L)
						}
						continue
					}
					break
				}
				val newTime = current.timeLeftSeconds - 1
				if (newTime <= 0) {
					endGame()
				} else {
					_uiState.value = current.copy(timeLeftSeconds = newTime)
				}
			}
		}
	}

	fun pauseGame() {
		val state = _uiState.value
		if (!state.isGameOver && !state.isPaused) {
			_uiState.value = state.copy(isPaused = true)
		}
	}

	fun resumeGame() {
		val state = _uiState.value
		if (state.isPaused) {
			_uiState.value = state.copy(isPaused = false)
		}
	}

	fun onCellClick(row: Int, col: Int) {
		val state = _uiState.value
		if (state.isGameOver || state.isPaused) return

		val grid = state.grid.map { it.toMutableList() }.toMutableList()
		val clickedType = grid[row][col].type

		// Find the connected "snake" sequence containing this cell (flood-fill)
		val sequence = findConnectedSequence(grid, row, col, clickedType)

		if (sequence.size >= 2) {
			val earnedPoints = sequence.size * POINTS_PER_CHIP
			val newScore = state.score + earnedPoints

			// Remove matched cells and fill with new ones
			audioManager.playDestroySound()
			for ((r, c) in sequence) {
				grid[r][c] = ChipCell(type = Random.nextInt(1, 7))
			}

			// Keep regenerating until there are available sequences
			var attempts = 0
			while (!hasAnySequence(grid) && attempts < 100) {
				for (r in 0 until rows) {
					for (c in 0 until columns) {
						grid[r][c] = ChipCell(type = Random.nextInt(1, 7))
					}
				}
				attempts++
			}

			if (!hasAnySequence(grid)) {
				_uiState.value = state.copy(
					grid = grid.map { it.toList() },
					score = newScore,
					isGameOver = true
				)
				saveResults(newScore)
				timerJob?.cancel()
			} else {
				_uiState.value = state.copy(
					grid = grid.map { it.toList() },
					score = newScore
				)
			}
		}
	}

	/**
	 * Flood-fill to find all connected cells of the same type (snake-like).
	 * Explores horizontally and vertically from the clicked cell.
	 */
	private fun findConnectedSequence(
		grid: List<List<ChipCell>>,
		startRow: Int,
		startCol: Int,
		type: Int
	): Set<Pair<Int, Int>> {
		val visited = mutableSetOf<Pair<Int, Int>>()
		val queue = ArrayDeque<Pair<Int, Int>>()
		queue.add(startRow to startCol)
		visited.add(startRow to startCol)

		val directions = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

		while (queue.isNotEmpty()) {
			val (r, c) = queue.removeFirst()
			for ((dr, dc) in directions) {
				val nr = r + dr
				val nc = c + dc
				val pos = nr to nc
				if (nr in 0 until rows && nc in 0 until columns &&
					pos !in visited && grid[nr][nc].type == type
				) {
					visited.add(pos)
					queue.add(pos)
				}
			}
		}

		return visited
	}

	private fun hasAnySequence(grid: List<List<ChipCell>>): Boolean {
		// Check if any cell has at least one neighbor of the same type
		for (r in 0 until rows) {
			for (c in 0 until columns) {
				val type = grid[r][c].type
				// Check right
				if (c + 1 < columns && grid[r][c + 1].type == type) return true
				// Check down
				if (r + 1 < rows && grid[r + 1][c].type == type) return true
			}
		}
		return false
	}

	private fun endGame() {
		val state = _uiState.value
		_uiState.value = state.copy(
			timeLeftSeconds = 0,
			isGameOver = true
		)
		saveResults(state.score)
		timerJob?.cancel()
	}

	private fun saveResults(score: Int) {
		// Update currency
		val newCurrency = gamePreferences.getCurrency() + score
		gamePreferences.saveCurrency(newCurrency)
		_uiState.value = _uiState.value.copy(currency = newCurrency)

		// Update level score if better
		val currentLevelScore = gamePreferences.getLevelScore(level)
		if (score > currentLevelScore) {
			gamePreferences.saveLevelScore(level, score)
		}

		// Update best score
		val currentBestScore = gamePreferences.getBestScore()
		if (score > currentBestScore) {
			gamePreferences.saveBestScore(score)
		}
	}

	override fun onCleared() {
		super.onCleared()
		timerJob?.cancel()
	}
}
