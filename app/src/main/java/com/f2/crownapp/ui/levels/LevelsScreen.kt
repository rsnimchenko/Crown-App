@file:OptIn(ExperimentalLayoutApi::class)

package com.f2.crownapp.ui.levels

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f2.crownapp.R
import com.f2.crownapp.ui.components.OutlinedText
import com.f2.crownapp.ui.theme.LocalBackgroundTheme
import com.f2.crownapp.ui.theme.StrokeBlack
import com.f2.crownapp.ui.theme.StrokeWhite
import com.f2.crownapp.ui.theme.TextBlack
import com.f2.crownapp.ui.theme.TextWhite

@Composable
fun LevelsScreen(
	onHomeClick: () -> Unit,
	onSettingsClick: () -> Unit,
	onLevelClick: (Int) -> Unit,
	viewModel: LevelsViewModel = hiltViewModel()
) {
	val levels by viewModel.levels.collectAsState()

	Box(modifier = Modifier.fillMaxSize()) {
		// Background
		Image(
			painter = painterResource(id = LocalBackgroundTheme.current),
			contentDescription = null,
			modifier = Modifier.fillMaxSize(),
			contentScale = ContentScale.Crop
		)

		Column(
			modifier = Modifier
				.fillMaxSize()
				.windowInsetsPadding(
					WindowInsets.systemBarsIgnoringVisibility
				),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			// Top buttons row
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.padding(horizontal = 8.dp),
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Image(
					painter = painterResource(id = R.drawable.img_button_home),
					contentDescription = stringResource(R.string.btn_home),
					modifier = Modifier
						.size(56.dp)
						.clickable(
							interactionSource = remember { MutableInteractionSource() },
							indication = null,
							onClick = onHomeClick
						),
					contentScale = ContentScale.Fit
				)
				Image(
					painter = painterResource(id = R.drawable.img_button_settings),
					contentDescription = stringResource(R.string.btn_settings),
					modifier = Modifier
						.size(56.dp)
						.clickable(
							interactionSource = remember { MutableInteractionSource() },
							indication = null,
							onClick = onSettingsClick
						),
					contentScale = ContentScale.Fit
				)
			}

			Spacer(modifier = Modifier.height(16.dp))

			// LEVELS title
			OutlinedText(
				text = stringResource(R.string.title_levels),
				fillColor = TextWhite,
				strokeColor = StrokeBlack,
				fontSize = 80.sp
			)

			Spacer(modifier = Modifier.weight(1f))

			// Levels grid
			LazyVerticalGrid(
				columns = GridCells.Fixed(2),
				modifier = Modifier
					.fillMaxWidth()
					.windowInsetsPadding(
						WindowInsets.systemBarsIgnoringVisibility
					)
					.padding(horizontal = 24.dp),
				horizontalArrangement = Arrangement.spacedBy(16.dp),
				verticalArrangement = Arrangement.spacedBy(16.dp)
			) {
				items(levels) { levelInfo ->
					LevelItem(
						levelInfo = levelInfo,
						onClick = {
							if (levelInfo.isUnlocked) {
								onLevelClick(levelInfo.level)
							}
						}
					)
				}
			}
		}
	}
}

@Composable
private fun LevelItem(
	levelInfo: LevelInfo,
	onClick: () -> Unit
) {
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = Modifier
			.clickable(
				interactionSource = remember { MutableInteractionSource() },
				indication = null,
				onClick = onClick
			)
	) {
		Box(
			modifier = Modifier
				.fillMaxWidth(),
			contentAlignment = Alignment.Center
		) {
			if (levelInfo.isUnlocked) {
				// Unlocked level
				Image(
					painter = painterResource(id = R.drawable.img_bg_label),
					contentDescription = null,
//					modifier = Modifier.fillMaxSize(),
					contentScale = ContentScale.FillBounds
				)
				OutlinedText(
					text = levelInfo.level.toString(),
					fillColor = TextBlack,
					strokeColor = StrokeWhite,
					fontSize = 80.sp
				)
			} else {
				// Locked level
				Image(
					painter = painterResource(id = R.drawable.img_bg_label_dark),
					contentDescription = null,
//					modifier = Modifier.fillMaxSize(),
					contentScale = ContentScale.FillBounds
				)
				Image(
					painter = painterResource(id = R.drawable.img_lock),
					contentDescription = stringResource(R.string.level_locked),
					modifier = Modifier.size(48.dp),
					contentScale = ContentScale.Fit
				)
			}
		}

		Spacer(modifier = Modifier.height(0.dp))

		// Score text below the level item
		val scoreText = if (levelInfo.isUnlocked) {
			"${levelInfo.score} / ${levelInfo.requiredScore}"
		} else {
			"0 / ${levelInfo.requiredScore}"
		}
		OutlinedText(
			text = scoreText,
			fillColor = TextWhite,
			strokeColor = StrokeBlack,
			fontSize = 20.sp
		)
	}
}