package com.josense.inf.topic.uirender.blur.shadowview.drop

import androidx.annotation.ColorInt
import androidx.compose.ui.graphics.Color

data class DropShadowSpec(
    val blurRadius: Float = 0F,
    val spread: Float = 0F,
    val offsetX: Float = 0F,
    val offsetY: Float = 0F,
    val color: Color = Color.LightGray,
)
