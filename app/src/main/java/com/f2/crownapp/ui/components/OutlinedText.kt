package com.f2.crownapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import com.f2.crownapp.ui.theme.ChangaOne

@Composable
fun OutlinedText(
	text: String,
	modifier: Modifier = Modifier,
	fillColor: Color,
	strokeColor: Color,
	fontSize: TextUnit,
	strokeWidth: Float = 8f,
	textAlign: TextAlign = TextAlign.Center
) {
	Box(
		modifier = modifier,
		contentAlignment = Alignment.Center
	) {
		// Stroke layer
		Text(
			text = text,
			style = TextStyle(
				fontFamily = ChangaOne,
				fontWeight = FontWeight.Normal,
				fontSize = fontSize,
				color = strokeColor,
				textAlign = textAlign,
				drawStyle = Stroke(
					width = strokeWidth,
					join = StrokeJoin.Round
				)
			)
		)
		// Fill layer
		Text(
			text = text,
			style = TextStyle(
				fontFamily = ChangaOne,
				fontWeight = FontWeight.Normal,
				fontSize = fontSize,
				color = fillColor,
				textAlign = textAlign
			)
		)
	}
}
