@file:OptIn(ExperimentalLayoutApi::class)

package com.f2.crownapp.ui.shop

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.tooling.preview.Devices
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
fun ShopScreen(
	onHomeClick: () -> Unit,
	onSettingsClick: () -> Unit,
	viewModel: ShopViewModel = hiltViewModel()
) {
	val currency by viewModel.currency.collectAsState()
	val unlockedBackgrounds by viewModel.unlockedBackgrounds.collectAsState()
	val selectedBackground by viewModel.selectedBackgroundFlow.collectAsState()
	val currentBgResId = LocalBackgroundTheme.current

	LaunchedEffect(Unit) {
		viewModel.refreshData()
	}

	Box(modifier = Modifier.fillMaxSize()) {
		// Dynamic Background
		Image(
			painter = painterResource(id = currentBgResId),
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
			// Top bar: Home + Settings
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically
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

			// Currency Counter
			Box(contentAlignment = Alignment.Center) {
				Image(
					painter = painterResource(id = R.drawable.img_bg_label_small),
					contentDescription = null,
					contentScale = ContentScale.FillBounds,
					modifier = Modifier.matchParentSize()
				)
				OutlinedText(
					text = currency.toString(),
					fillColor = TextBlack,
					strokeColor = StrokeWhite,
					fontSize = 32.sp,
					modifier = Modifier.padding(horizontal = 48.dp, vertical = 24.dp)
				)
			}

			Spacer(modifier = Modifier.height(32.dp))

			// Shop content
			Box(
				modifier = Modifier
					.fillMaxWidth()
					.weight(1f)
					.padding(bottom = 32.dp),
				contentAlignment = Alignment.TopCenter
			) {
				Image(
					painter = painterResource(id = R.drawable.img_bg_label),
					contentDescription = null,
					modifier = Modifier.fillMaxSize(),
					contentScale = ContentScale.FillBounds
				)

				Column(
					modifier = Modifier
						.fillMaxSize()
						.padding(horizontal = 24.dp, vertical = 32.dp),
					horizontalAlignment = Alignment.CenterHorizontally
				) {
					// Title
					OutlinedText(
						text = stringResource(R.string.title_shop),
						fillColor = TextWhite,
						strokeColor = StrokeBlack,
						fontSize = 50.sp
					)

					Spacer(modifier = Modifier.height(24.dp))

					// Grid of backgrounds (2x2)
					val shopItems = listOf(1, 2, 3, 4)
					LazyVerticalGrid(
						columns = GridCells.Fixed(2),
						horizontalArrangement = Arrangement.spacedBy(16.dp),
						verticalArrangement = Arrangement.spacedBy(16.dp),
						modifier = Modifier.fillMaxWidth()
					) {
						items(shopItems) { id ->
							ShopItem(
								id = id,
								isUnlocked = id in unlockedBackgrounds,
								isSelected = id == selectedBackground,
								price = ShopViewModel.BACKGROUND_PRICES[id] ?: 0,
								onSelect = { viewModel.selectBackground(id) },
								onBuy = { viewModel.buyBackground(id) }
							)
						}
					}
				}
			}
		}
	}
}

@Composable
private fun ShopItem(
	id: Int,
	isUnlocked: Boolean,
	isSelected: Boolean,
	price: Int,
	onSelect: () -> Unit,
	onBuy: () -> Unit
) {
	val shopItemResId = when (id) {
		1 -> R.drawable.img_shop_item_1
		2 -> R.drawable.img_shop_item_2
		3 -> R.drawable.img_shop_item_3
		4 -> R.drawable.img_shop_item_4
		else -> R.drawable.img_shop_item_1
	}

	val priceStringId = when (price) {
		100 -> R.string.price_100
		200 -> R.string.price_200
		400 -> R.string.price_400
		else -> R.string.price_100
	}

	Box(
		modifier = Modifier
			.aspectRatio(0.95f)
			.fillMaxWidth()
	) {

		Image(
			painter = painterResource(R.drawable.img_bg_label),
			contentDescription = null,
			modifier = Modifier.fillMaxSize(),
			contentScale = ContentScale.FillBounds
		)

		// Центральная картинка — всегда по центру
		Image(
			painter = painterResource(shopItemResId),
			contentDescription = null,
			modifier = Modifier
				.align(Alignment.Center)
				.fillMaxWidth(0.45f)
				.aspectRatio(0.6f),
			contentScale = ContentScale.Fit
		)

		// Нижняя кнопка
		if (!isSelected) {
			Box(
				modifier = Modifier
					.align(Alignment.BottomCenter)
					.padding(12.dp)
					.fillMaxWidth()
					.height(50.dp)
					.clickable(
						interactionSource = remember { MutableInteractionSource() },
						indication = null
					) {
						if (isUnlocked) onSelect() else onBuy()
					},
				contentAlignment = Alignment.Center
			) {

				Image(
					painter = painterResource(R.drawable.img_bg_button),
					contentDescription = null,
					modifier = Modifier.fillMaxSize(),
					contentScale = ContentScale.FillBounds
				)

				OutlinedText(
					text = if (isUnlocked)
						stringResource(R.string.btn_select)
					else
						stringResource(priceStringId),
					fillColor = TextBlack,
					strokeColor = StrokeWhite,
					fontSize = 24.sp
				)
			}
		}
	}
}
