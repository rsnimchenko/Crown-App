@file:OptIn(ExperimentalLayoutApi::class)

package com.f2.crownapp.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.f2.crownapp.R
import com.f2.crownapp.ui.components.OutlinedText
import com.f2.crownapp.ui.theme.LocalBackgroundTheme
import com.f2.crownapp.ui.theme.StrokeBlack
import com.f2.crownapp.ui.theme.StrokeWhite
import com.f2.crownapp.ui.theme.TextBlack
import com.f2.crownapp.ui.theme.TextWhite

@Composable
fun GameScreen(
	onBackToMenu: () -> Unit,
	onSettingsClick: () -> Unit,
	viewModel: GameViewModel = hiltViewModel()
) {
	val state by viewModel.uiState.collectAsState()

	// Pause on system back press
	BackHandler(enabled = !state.isGameOver) {
		viewModel.pauseGame()
	}

	// Pause on app going to background
	val lifecycleOwner = LocalLifecycleOwner.current
	DisposableEffect(lifecycleOwner) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_PAUSE) {
				viewModel.pauseGame()
			}
		}
		lifecycleOwner.lifecycle.addObserver(observer)
		onDispose {
			lifecycleOwner.lifecycle.removeObserver(observer)
		}
	}

	Box(modifier = Modifier.fillMaxSize()) {
		// ---- Layer 1: Background ----
		Image(
			painter = painterResource(id = LocalBackgroundTheme.current),
			contentDescription = null,
			modifier = Modifier.fillMaxSize(),
			contentScale = ContentScale.Crop
		)

		// ---- Layer 2: Game content ----
		Column(
			modifier = Modifier
				.fillMaxSize()
				.windowInsetsPadding(
					WindowInsets.systemBarsIgnoringVisibility
				)
				.padding(start = 8.dp, end = 8.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			// Top bar: currency + pause
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically
			) {
				// Currency counter
				Box(contentAlignment = Alignment.Center) {
					Image(
						painter = painterResource(id = R.drawable.img_bg_label_small),
						contentDescription = null,
						modifier = Modifier.matchParentSize(),
						contentScale = ContentScale.FillBounds
					)
					OutlinedText(
						text = state.currency.toString(),
						fillColor = TextBlack,
						strokeColor = StrokeWhite,
						fontSize = 32.sp,
						modifier = Modifier.padding(horizontal = 40.dp, vertical = 8.dp)
					)
				}

				// Pause button
				Image(
					painter = painterResource(id = R.drawable.img_button_pause),
					contentDescription = stringResource(R.string.btn_pause),
					modifier = Modifier
						.size(56.dp)
						.clickable(
							interactionSource = remember { MutableInteractionSource() },
							indication = null,
							onClick = { viewModel.pauseGame() }
						),
					contentScale = ContentScale.Fit
				)
			}

			Spacer(modifier = Modifier.height(12.dp))

			// Timer
			Box(contentAlignment = Alignment.Center) {
				Image(
					painter = painterResource(id = R.drawable.img_bg_label_small),
					contentDescription = null,
					modifier = Modifier.matchParentSize(),
					contentScale = ContentScale.FillBounds
				)
				Column(
					horizontalAlignment = Alignment.CenterHorizontally,
					modifier = Modifier.padding(horizontal = 40.dp, vertical = 24.dp)
				) {
					OutlinedText(
						text = stringResource(R.string.label_time),
						fillColor = TextBlack,
						strokeColor = StrokeWhite,
						fontSize = 30.sp
					)
					OutlinedText(
						text = formatTime(state.timeLeftSeconds),
						fillColor = TextWhite,
						strokeColor = StrokeBlack,
						fontSize = 40.sp
					)
				}
			}

			Spacer(modifier = Modifier.height(12.dp))

			// Score and Level row
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceEvenly
			) {
				// Score
				Box(
					contentAlignment = Alignment.Center,
					modifier = Modifier.weight(1f)
				) {
					Image(
						painter = painterResource(id = R.drawable.img_bg_label_small),
						contentDescription = null,
						modifier = Modifier.matchParentSize(),
						contentScale = ContentScale.FillBounds
					)
					Column(
						horizontalAlignment = Alignment.CenterHorizontally,
						modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
					) {
						OutlinedText(
							text = stringResource(R.string.label_score),
							fillColor = TextBlack,
							strokeColor = StrokeWhite,
							fontSize = 30.sp
						)
						OutlinedText(
							text = state.score.toString(),
							fillColor = TextWhite,
							strokeColor = StrokeBlack,
							fontSize = 40.sp
						)
					}
				}

				// Level
				Box(
					contentAlignment = Alignment.Center,
					modifier = Modifier.weight(1f)
				) {
					Image(
						painter = painterResource(id = R.drawable.img_bg_label_small),
						contentDescription = null,
						modifier = Modifier.matchParentSize(),
						contentScale = ContentScale.FillBounds
					)
					Column(
						horizontalAlignment = Alignment.CenterHorizontally,
						modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
					) {
						OutlinedText(
							text = stringResource(R.string.label_level),
							fillColor = TextBlack,
							strokeColor = StrokeWhite,
							fontSize = 30.sp
						)
						OutlinedText(
							text = state.level.toString(),
							fillColor = TextWhite,
							strokeColor = StrokeBlack,
							fontSize = 40.sp
						)
					}
				}
			}

			Spacer(modifier = Modifier.weight(1f))

			// Game grid
			if (state.grid.isNotEmpty()) {
				LazyVerticalGrid(
					columns = GridCells.Fixed(state.columns),
					modifier = Modifier
						.fillMaxWidth()
						.padding(bottom = 24.dp),
					horizontalArrangement = Arrangement.spacedBy(2.dp),
					verticalArrangement = Arrangement.spacedBy(2.dp),
					userScrollEnabled = false
				) {
					items(state.rows * state.columns) { index ->
						val row = index / state.columns
						val col = index % state.columns
						val cell = state.grid[row][col]
						val drawableRes = GameViewModel.CHIP_DRAWABLES[cell.type]
							?: R.drawable.img_game_1

						Box(
							modifier = Modifier
								.aspectRatio(1f)
								.background(Color.Black)
								.clickable(
									interactionSource = remember { MutableInteractionSource() },
									indication = null,
									onClick = { viewModel.onCellClick(row, col) }
								),
							contentAlignment = Alignment.Center
						) {
							Image(
								painter = painterResource(id = drawableRes),
								contentDescription = null,
								modifier = Modifier.fillMaxSize(),
								contentScale = ContentScale.Fit
							)
						}
					}
				}
			}

			Spacer(modifier = Modifier.weight(1f))
		}

		// ---- Layer 3: Pause overlay ----
		if (state.isPaused) {
			// Semi-transparent scrim
			Box(
				modifier = Modifier
					.fillMaxSize()
					.background(Color.Black.copy(alpha = 0.5f))
					.clickable(
						interactionSource = remember { MutableInteractionSource() },
						indication = null,
						onClick = { /* consume clicks */ }
					)
			)

			// Resume button - top right
			Image(
				painter = painterResource(id = R.drawable.img_button_resume),
				contentDescription = stringResource(R.string.btn_resume),
				modifier = Modifier
					.align(Alignment.TopEnd)
					.windowInsetsPadding(
						WindowInsets.systemBarsIgnoringVisibility
					)
					.padding(end = 8.dp)
					.size(56.dp)
					.clickable(
						interactionSource = remember { MutableInteractionSource() },
						indication = null,
						onClick = { viewModel.resumeGame() }
					),
				contentScale = ContentScale.Fit
			)

			// Pause dialog content - center
			Box(
				modifier = Modifier
					.align(Alignment.Center)
					.fillMaxWidth(0.95f),
				contentAlignment = Alignment.Center
			) {
				Image(
					painter = painterResource(id = R.drawable.img_bg_label),
					contentDescription = null,
					modifier = Modifier.matchParentSize(),
					contentScale = ContentScale.FillBounds
				)
				Column(
					horizontalAlignment = Alignment.CenterHorizontally,
					verticalArrangement = Arrangement.spacedBy(12.dp),
					modifier = Modifier.padding(horizontal = 48.dp, vertical = 54.dp)
				) {
					OutlinedText(
						text = stringResource(R.string.title_pause),
						fillColor = TextWhite,
						strokeColor = StrokeBlack,
						fontSize = 50.sp
					)

					Spacer(modifier = Modifier.height(8.dp))

					val btnModifier = Modifier.fillMaxWidth()
					OverlayButton(
						text = stringResource(R.string.btn_resume),
						onClick = { viewModel.resumeGame() },
						modifier = btnModifier
					)
					OverlayButton(
						text = stringResource(R.string.btn_restart),
						onClick = { viewModel.restartGame() },
						modifier = btnModifier
					)
					OverlayButton(
						text = stringResource(R.string.btn_settings),
						onClick = onSettingsClick,
						modifier = btnModifier
					)
					OverlayButton(
						text = stringResource(R.string.btn_back_home),
						onClick = onBackToMenu,
						modifier = btnModifier
					)
				}
			}
		}

		// ---- Layer 4: Game Over overlay ----
		if (state.isGameOver) {
			// Semi-transparent scrim
			Box(
				modifier = Modifier
					.fillMaxSize()
					.background(Color.Black.copy(alpha = 0.5f))
					.clickable(
						interactionSource = remember { MutableInteractionSource() },
						indication = null,
						onClick = { /* consume clicks */ }
					)
			)

			// Home button - top left
			Image(
				painter = painterResource(id = R.drawable.img_button_home),
				contentDescription = stringResource(R.string.btn_home),
				modifier = Modifier
					.align(Alignment.TopStart)
					.windowInsetsPadding(
						WindowInsets.systemBarsIgnoringVisibility
					)
					.padding(start = 8.dp)
					.size(56.dp)
					.clickable(
						interactionSource = remember { MutableInteractionSource() },
						indication = null,
						onClick = onBackToMenu
					),
				contentScale = ContentScale.Fit
			)

			// Game Over dialog content - center
			Box(
				modifier = Modifier
					.align(Alignment.Center)
					.fillMaxWidth(0.95f),
				contentAlignment = Alignment.Center
			) {
				Image(
					painter = painterResource(id = R.drawable.img_bg_label),
					contentDescription = null,
					modifier = Modifier.matchParentSize(),
					contentScale = ContentScale.FillBounds
				)
				Column(
					horizontalAlignment = Alignment.CenterHorizontally,
					modifier = Modifier.padding(horizontal = 40.dp, vertical = 32.dp)
				) {
					OutlinedText(
						text = stringResource(R.string.game_over),
						fillColor = TextBlack,
						strokeColor = StrokeWhite,
						fontSize = 50.sp
					)

					Spacer(modifier = Modifier.height(16.dp))

					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.SpaceEvenly
					) {
						Column(
							horizontalAlignment = Alignment.CenterHorizontally
						) {
							OutlinedText(
								text = stringResource(R.string.label_balance),
								fillColor = TextBlack,
								strokeColor = StrokeWhite,
								fontSize = 32.sp
							)
							Box(contentAlignment = Alignment.Center) {
								Image(
									painter = painterResource(id = R.drawable.img_bg_label_small),
									contentDescription = null,
									modifier = Modifier.matchParentSize(),
									contentScale = ContentScale.FillBounds
								)
								OutlinedText(
									text = state.currency.toString(),
									fillColor = TextWhite,
									strokeColor = StrokeBlack,
									fontSize = 50.sp,
									modifier = Modifier.padding(12.dp)
								)
							}
						}

						Column(
							horizontalAlignment = Alignment.CenterHorizontally
						) {
							OutlinedText(
								text = stringResource(R.string.label_score),
								fillColor = TextBlack,
								strokeColor = StrokeWhite,
								fontSize = 32.sp
							)
							Box(contentAlignment = Alignment.Center) {
								Image(
									painter = painterResource(id = R.drawable.img_bg_label_small),
									contentDescription = null,
									modifier = Modifier.matchParentSize(),
									contentScale = ContentScale.FillBounds
								)
								OutlinedText(
									text = state.score.toString(),
									fillColor = TextWhite,
									strokeColor = StrokeBlack,
									fontSize = 50.sp,
									modifier = Modifier.padding(12.dp)
								)
							}
						}
					}

					Column(
						horizontalAlignment = Alignment.CenterHorizontally
					) {
						OutlinedText(
							text = stringResource(R.string.label_level),
							fillColor = TextBlack,
							strokeColor = StrokeWhite,
							fontSize = 32.sp
						)
						Box(contentAlignment = Alignment.Center) {
							Image(
								painter = painterResource(id = R.drawable.img_bg_label_small),
								contentDescription = null,
								modifier = Modifier.matchParentSize(),
								contentScale = ContentScale.FillBounds
							)
							OutlinedText(
								text = state.level.toString(),
								fillColor = TextWhite,
								strokeColor = StrokeBlack,
								fontSize = 50.sp,
								modifier = Modifier.padding(vertical = 12.dp, horizontal = 48.dp)
							)
						}
					}
				}
			}
		}
	}
}

@Composable
private fun OverlayButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	Box(
		modifier = modifier
			.wrapContentHeight()
			.clickable(
				interactionSource = remember { MutableInteractionSource() },
				indication = null,
				onClick = onClick
			),
		contentAlignment = Alignment.Center
	) {
		Image(
			painter = painterResource(id = R.drawable.img_bg_button),
			contentDescription = null,
			modifier = Modifier.matchParentSize(),
			contentScale = ContentScale.FillBounds
		)
		OutlinedText(
			text = text,
			fillColor = TextBlack,
			strokeColor = StrokeWhite,
			fontSize = 32.sp,
			modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp)
		)
	}
}

private fun formatTime(totalSeconds: Int): String {
	val minutes = totalSeconds / 60
	val seconds = totalSeconds % 60
	return "%02d:%02d".format(minutes, seconds)
}
