@file:OptIn(ExperimentalLayoutApi::class)

package com.f2.crownapp.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
fun SettingsScreen(
	onHomeClick: () -> Unit,
	onPrivacyPolicyClick: () -> Unit,
	viewModel: SettingsViewModel = hiltViewModel()
) {
	val musicEnabled by viewModel.musicEnabled.collectAsState()
	val soundEnabled by viewModel.soundEnabled.collectAsState()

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
				)
				.padding(start = 8.dp, end = 8.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			// Home button - top left
			Box(modifier = Modifier.fillMaxWidth()) {
				Image(
					painter = painterResource(id = R.drawable.img_button_home),
					contentDescription = stringResource(R.string.btn_home),
					modifier = Modifier
						.align(Alignment.CenterStart)
						.size(56.dp)
						.clickable(
							interactionSource = remember { MutableInteractionSource() },
							indication = null,
							onClick = onHomeClick
						),
					contentScale = ContentScale.Fit
				)
			}

			Spacer(modifier = Modifier.height(16.dp))

			// Title
			OutlinedText(
				text = stringResource(R.string.title_settings),
				fillColor = TextWhite,
				strokeColor = StrokeBlack,
				fontSize = 50.sp
			)

			Spacer(modifier = Modifier.height(32.dp))

			// Buttons
			val buttonModifier = Modifier.fillMaxWidth(0.8f)

			SettingsButton(
				text = stringResource(R.string.btn_privacy_policy),
				onClick = onPrivacyPolicyClick,
				modifier = buttonModifier
			)

			Spacer(modifier = Modifier.height(16.dp))

			SettingsButton(
				text = if (musicEnabled)
					stringResource(R.string.btn_music_on)
				else
					stringResource(R.string.btn_music_off),
				onClick = { viewModel.toggleMusic() },
				modifier = buttonModifier
			)

			Spacer(modifier = Modifier.height(16.dp))

			SettingsButton(
				text = if (soundEnabled)
					stringResource(R.string.btn_sound_on)
				else
					stringResource(R.string.btn_sound_off),
				onClick = { viewModel.toggleSound() },
				modifier = buttonModifier
			)
		}
	}
}

@Composable
private fun SettingsButton(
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
			fontSize = 40.sp,
			modifier = Modifier.padding(horizontal = 48.dp, vertical = 16.dp)
		)
	}
}
