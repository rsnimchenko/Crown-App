@file:OptIn(ExperimentalLayoutApi::class)

package com.f2.crownapp.ui.settings

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.f2.crownapp.R
import com.f2.crownapp.ui.theme.LocalBackgroundTheme

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
	url: String,
	onBackClick: () -> Unit
) {
	Box(modifier = Modifier.fillMaxSize()) {
		// Dynamic Background
		Image(
			painter = painterResource(id = LocalBackgroundTheme.current),
			contentDescription = null,
			modifier = Modifier.fillMaxSize(),
			contentScale = ContentScale.Crop
		)

		AndroidView(
			factory = { context ->
				WebView(context).apply {
					webViewClient = WebViewClient()
					settings.javaScriptEnabled = true
					loadUrl(url)
				}
			},
			modifier = Modifier.fillMaxSize()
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
					onClick = onBackClick
				),
			contentScale = ContentScale.Fit
		)
	}
}
