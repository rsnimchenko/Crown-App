@file:OptIn(ExperimentalLayoutApi::class)

package com.f2.crownapp.ui.profile

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.f2.crownapp.R
import com.f2.crownapp.ui.components.OutlinedText
import com.f2.crownapp.ui.theme.ChangaOne
import com.f2.crownapp.ui.theme.CrownAppComposeTheme
import com.f2.crownapp.ui.theme.LocalBackgroundTheme
import com.f2.crownapp.ui.theme.StrokeBlack
import com.f2.crownapp.ui.theme.StrokeWhite
import com.f2.crownapp.ui.theme.TextBlack
import com.f2.crownapp.ui.theme.TextWhite

@Composable
fun ProfileScreen(
	onHomeClick: () -> Unit,
	onSettingsClick: () -> Unit,
	viewModel: ProfileViewModel = hiltViewModel()
) {
	val username by viewModel.username.collectAsState()
	val avatarUri by viewModel.avatarUri.collectAsState()
	val context = LocalContext.current
	val currentBgResId = LocalBackgroundTheme.current

	// Gallery launcher
	val galleryLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.GetContent()
	) { uri: Uri? ->
		if (uri != null) {
			// Take persistent permission
			try {
				context.contentResolver.takePersistableUriPermission(
					uri,
					Intent.FLAG_GRANT_READ_URI_PERMISSION
				)
			} catch (_: Exception) { }
			viewModel.onAvatarPicked(uri)
		}
	}

	// Notification permission launcher
	val notificationLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.RequestPermission()
	) { /* granted or denied */ }

	Box(modifier = Modifier.fillMaxSize()) {
		// Background
		Image(
			painter = painterResource(id = currentBgResId),
			contentDescription = null,
			modifier = Modifier.fillMaxSize(),
			contentScale = ContentScale.Crop
		)

		Column(
			modifier = Modifier
				.fillMaxSize()
				.windowInsetsPadding(WindowInsets.systemBarsIgnoringVisibility)
				.padding(horizontal = 8.dp)
				.verticalScroll(rememberScrollState()),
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

			Spacer(modifier = Modifier.height(24.dp))

			// Avatar
			Box(
				modifier = Modifier
					.size(120.dp)
					.clickable(
						interactionSource = remember { MutableInteractionSource() },
						indication = null,
						onClick = { galleryLauncher.launch("image/*") }
					),
				contentAlignment = Alignment.Center
			) {
				// Background circle
				Image(
					painter = painterResource(id = R.drawable.img_bg_avatar),
					contentDescription = null,
					modifier = Modifier.fillMaxSize(),
					contentScale = ContentScale.Fit
				)

				// User photo or crown
				if (avatarUri != null) {
					AsyncImage(
						model = avatarUri,
						contentDescription = null,
						modifier = Modifier
							.size(200.dp)
							.clip(CircleShape),
						contentScale = ContentScale.Crop
					)
				} else {
					Image(
						painter = painterResource(id = R.drawable.img_crown),
						contentDescription = null,
						modifier = Modifier.size(120.dp),
						contentScale = ContentScale.Fit
					)
				}
			}

			Spacer(modifier = Modifier.height(20.dp))

			// Name input field
			Box(
				modifier = Modifier
					.fillMaxWidth(0.7f)
					.border(
						width = 2.dp,
						color = Color.White,
						shape = RoundedCornerShape(16.dp)
					)
					.padding(horizontal = 24.dp, vertical = 14.dp),
				contentAlignment = Alignment.Center
			) {
				BasicTextField(
					value = username,
					onValueChange = { viewModel.onUsernameChanged(it) },
					textStyle = TextStyle(
						color = Color.White,
						fontSize = 32.sp,
						textAlign = TextAlign.Center,
						fontFamily = ChangaOne
					),
					singleLine = true,
					cursorBrush = SolidColor(Color.White),
					modifier = Modifier.fillMaxWidth()
				)
			}

			Spacer(modifier = Modifier.weight(1f))

			// Buttons
			val btnModifier = Modifier.fillMaxWidth(0.8f)
			val btnFontSize = 32.sp

			ProfileButton(
				text = stringResource(R.string.btn_notification),
				onClick = {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
						notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
					}
				},
				modifier = btnModifier,
				fontSize = btnFontSize
			)

			Spacer(modifier = Modifier.height(12.dp))
			val shareText = stringResource(R.string.share_text)
			ProfileButton(
				text = stringResource(R.string.btn_share),
				onClick = {
					val sendIntent = Intent().apply {
						action = Intent.ACTION_SEND
						putExtra(Intent.EXTRA_TEXT, shareText)
						type = "text/plain"
					}
					context.startActivity(Intent.createChooser(sendIntent, null))
				},
				modifier = btnModifier,
				fontSize = btnFontSize
			)

			Spacer(modifier = Modifier.height(12.dp))

			ProfileButton(
				text = stringResource(R.string.btn_rate_us),
				onClick = {
					val intent = Intent(
						Intent.ACTION_VIEW,
						Uri.parse("https://play.google.com/store")
					)
					context.startActivity(intent)
				},
				modifier = btnModifier,
				fontSize = btnFontSize
			)

			Spacer(modifier = Modifier.height(12.dp))

			ProfileButton(
				text = stringResource(R.string.btn_delete_progress),
				onClick = { viewModel.deleteProgress() },
				modifier = btnModifier,
				fontSize = btnFontSize
			)

			Spacer(modifier = Modifier.height(12.dp))

			ProfileButton(
				text = stringResource(R.string.btn_save_changes),
				onClick = { viewModel.saveChanges() },
				modifier = btnModifier,
				fontSize = btnFontSize
			)

			Spacer(modifier = Modifier.height(32.dp))
		}
	}
}

@Composable
fun ProfileButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	fontSize: TextUnit = 40.sp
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
			fontSize = fontSize,
			modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp)
		)
	}
}
