package com.f2.crownapp.ui.theme

import androidx.compose.runtime.compositionLocalOf
import com.f2.crownapp.R

val LocalBackgroundTheme = compositionLocalOf { R.drawable.bg_1 }

fun getBackgroundDrawable(id: Int): Int = when(id) {
	1 -> R.drawable.bg_1
	2 -> R.drawable.bg_2
	3 -> R.drawable.bg_3
	4 -> R.drawable.bg_4
	else -> R.drawable.bg_1
}
