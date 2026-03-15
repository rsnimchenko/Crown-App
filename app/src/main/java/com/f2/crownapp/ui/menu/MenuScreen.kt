@file:OptIn(ExperimentalLayoutApi::class)

package com.f2.crownapp.ui.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.LineHeightStyle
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
fun MenuScreen(
	onStartClick: (Int) -> Unit,
	onShopClick: () -> Unit,
	onSettingsClick: () -> Unit,
	onLevelsClick: () -> Unit,
	onProfileClick: () -> Unit,
	viewModel: MenuViewModel = hiltViewModel()
) {
	LaunchedEffect(Unit) {
		viewModel.refreshData()
	}

	val currency by viewModel.currency.collectAsState()
	val bestScore by viewModel.bestScore.collectAsState()
	val lastUnlockedLevel by viewModel.lastUnlockedLevel.collectAsState()

	Box(modifier = Modifier.fillMaxSize()) {
		// Background
		Image(
			painter = painterResource(id = LocalBackgroundTheme.current),
			contentDescription = null,
			modifier = Modifier.fillMaxSize(),
			contentScale = ContentScale.Crop
		)

		// Currency counter - top left
		Box(
			modifier = Modifier
				.align(Alignment.TopStart)
				.windowInsetsPadding(
					WindowInsets.systemBarsIgnoringVisibility
				)
				.padding(start = 8.dp),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(id = R.drawable.img_bg_label_small),
				contentDescription = null,
				modifier = Modifier.matchParentSize(),
				contentScale = ContentScale.FillBounds
			)
			OutlinedText(
				text = currency.toString(),
				fillColor = TextBlack,
				strokeColor = StrokeWhite,
				fontSize = 32.sp,
				modifier = Modifier.padding(horizontal = 48.dp, vertical = 24.dp)
			)
		}

		Image(
			painter = painterResource(id = R.drawable.img_button_profile),
			contentDescription = null,
			modifier = Modifier
				.align(Alignment.TopEnd)
				.windowInsetsPadding(
					WindowInsets.systemBarsIgnoringVisibility
				)
				.padding(end = 8.dp, top = 12.dp)
				.clickable(
				interactionSource = remember { MutableInteractionSource() },
				indication = null,
				onClick = onProfileClick
			),
			contentScale = ContentScale.FillBounds
		)

		// Best score - upper third of screen
		Box(
			modifier = Modifier
				.fillMaxWidth()
				.fillMaxHeight(0.45f)
				.align(Alignment.TopCenter),
			contentAlignment = Alignment.BottomCenter
		) {
			Box(
				modifier = Modifier.width(IntrinsicSize.Max),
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
					verticalArrangement = Arrangement.spacedBy(20.dp),
					modifier = Modifier.padding(horizontal = 60.dp, vertical = 40.dp)
				) {
					OutlinedText(
						text = stringResource(R.string.best_score),
						fillColor = TextBlack,
						strokeColor = StrokeWhite,
						fontSize = 50.sp
					)
					OutlinedText(
						text = bestScore.toString(),
						fillColor = TextWhite,
						strokeColor = StrokeBlack,
						fontSize = 80.sp
					)
				}
			}
		}

		// Bottom buttons
		Column(
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.windowInsetsPadding(
					WindowInsets.systemBarsIgnoringVisibility
				)
				.fillMaxWidth(),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(16.dp)
		) {
			val buttonModifier = Modifier.fillMaxWidth(0.8f)
			MenuButton(
				text = stringResource(R.string.btn_start),
				onClick = { onStartClick(lastUnlockedLevel) },
				modifier = buttonModifier
			)
			MenuButton(
				text = stringResource(R.string.btn_shop),
				onClick = onShopClick,
				modifier = buttonModifier
			)
			MenuButton(
				text = stringResource(R.string.btn_settings),
				onClick = onSettingsClick,
				modifier = buttonModifier
			)
			MenuButton(
				text = stringResource(R.string.btn_levels),
				onClick = onLevelsClick,
				modifier = buttonModifier
			)
		}
	}
}

@Composable
private fun MenuButton(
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
			fontSize = 50.sp,
			modifier = Modifier.padding(horizontal = 48.dp, vertical = 16.dp)
		)
	}
}
