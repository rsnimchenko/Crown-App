package com.f2.crownapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.f2.crownapp.R

val ChangaOne = FontFamily(
	Font(R.font.changa_one, FontWeight.Normal)
)

val Typography = Typography(
	bodyLarge = TextStyle(
		fontFamily = ChangaOne,
		fontWeight = FontWeight.Normal,
		fontSize = 16.sp,
		lineHeight = 24.sp,
		letterSpacing = 0.5.sp
	),
	titleLarge = TextStyle(
		fontFamily = ChangaOne,
		fontWeight = FontWeight.Normal,
		fontSize = 22.sp,
		lineHeight = 28.sp,
		letterSpacing = 0.sp
	),
	labelSmall = TextStyle(
		fontFamily = ChangaOne,
		fontWeight = FontWeight.Normal,
		fontSize = 11.sp,
		lineHeight = 16.sp,
		letterSpacing = 0.5.sp
	)
)