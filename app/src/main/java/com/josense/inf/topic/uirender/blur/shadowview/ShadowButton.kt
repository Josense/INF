package com.josense.inf.topic.uirender.blur.shadowview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.josense.boxshadow.BoxShadow
import com.josense.boxshadow.BoxShadowLayout
import com.josense.boxshadow.Corners
import com.josense.boxshadow.InnerShadow

data class ShadowLayer(
    val color: Color,
    val offsetX: Dp = 0.dp,
    val offsetY: Dp = 0.dp,
    val blur: Dp = 0.dp,
    val spread: Dp = 0.dp,
)

/** The content determines the face size. The modifier sizes the whole host, including shadow space. */
@Composable
fun ShadowBox(
    modifier: Modifier = Modifier,
    radius: Dp = 0.dp,
    fillColor: Color = Color.Transparent,
    strokeWidth: Dp = 0.dp,
    strokeColor: Color = Color.Transparent,
    outer: ShadowLayer? = null,
    inner: ShadowLayer? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val parent = rememberCompositionContext()
    val currentContent by rememberUpdatedState(content)
    val contentRadius by rememberUpdatedState((radius - strokeWidth).coerceAtLeast(0.dp))

    key(parent) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                BoxShadowLayout(context).apply {
                    addView(ComposeView(context).apply {
                        setParentCompositionContext(parent)
                        setContent {
                            Box(
                                Modifier.clip(RoundedCornerShape(contentRadius)),
                                contentAlignment = Alignment.Center,
                                content = currentContent,
                            )
                        }
                    })
                }
            },
            update = { layout ->
                with(density) {
                    val corners = Corners(radius.toPx())
                    layout.boxFillColor = fillColor.toArgb()
                    layout.boxStrokeWidth = strokeWidth.toPx()
                    layout.boxStrokeColor = strokeColor.toArgb()
                    layout.shadow = outer?.let {
                        BoxShadow(corners, it.blur.toPx(), it.spread.toPx(), it.offsetX.toPx(),
                            it.offsetY.toPx(), it.color.toArgb())
                    } ?: BoxShadow(corners, color = android.graphics.Color.TRANSPARENT)
                    layout.innerShadow = inner?.let {
                        InnerShadow(it.blur.toPx(), it.spread.toPx(), it.offsetX.toPx(),
                            it.offsetY.toPx(), it.color.toArgb())
                    }
                }
            },
        )
    }
}

internal data class Layer(val x: Int, val y: Int, val blur: Int, val spread: Int, val color: String) {
    fun label() = "$x $y $blur $spread\n$color"
}

internal data class Preset(val number: Int, val outer: Layer?, val inner: Layer? = null, val radius: Int = 5)

internal val presets = listOf(
    Preset(11, Layer(0, 6, 24, 0, "#30384D64")),
    Preset(14, Layer(0, 50, 100, -20, "#564E446C"), Layer(0, -2, 6, 0, "#48566880")),
    Preset(21, Layer(0, 4, 6, -1, "#70495966"), Layer(0, 1, 0, 0, "#408AA9AC")),
    Preset(60, Layer(10, -10, 0, 0, "#FF78B9AB"), Layer(0, 0, 0, 2, "#FF275F64"), radius = 0),
    Preset(50, Layer(5, 5, 0, 0, "#A1BC8466")),
    Preset(62, null, Layer(3, 3, 6, 0, "#FFB3C8CA"))
)

private fun Layer.asComposeLayer() = ShadowLayer(
    color = Color(android.graphics.Color.parseColor(color)),
    offsetX = x.dp, offsetY = y.dp, blur = blur.dp, spread = spread.dp,
)

@Composable
private fun PresetCard(preset: Preset) {
    ShadowBox(
        // Center the card face within its cell even for asymmetric shadow insets.
        modifier = Modifier.wrapContentSize(unbounded = true)
            .offset(x = (preset.outer?.x ?: 0).dp, y = (preset.outer?.y ?: 0).dp),
        radius = preset.radius.dp,
        fillColor = Color.White,
        outer = preset.outer?.asComposeLayer(),
        inner = preset.inner?.asComposeLayer(),
    ) {
        Box(Modifier.size(145.dp), contentAlignment = Alignment.Center) {
            BasicText(
                text = listOfNotNull(preset.outer?.label(), preset.inner?.let { "inset  ${it.label()}" })
                    .joinToString("\n\n"),
                style = TextStyle(color = Color(0xFF475569), fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp, textAlign = TextAlign.Center),
            )
        }
    }
}

@Composable
fun ShadowGallery() {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.White).systemBarsPadding()) {
        val columns = if (maxWidth >= 360.dp) 2 else 1
        Column(Modifier.fillMaxWidth()) {
            for (row in presets.chunked(columns)) {
                Row {
                    for (preset in row) {
                        Box(Modifier.weight(1f).height(210.dp), contentAlignment = Alignment.Center) {
                            PresetCard(preset)
                        }
                    }
                }
            }
        }
    }
}
