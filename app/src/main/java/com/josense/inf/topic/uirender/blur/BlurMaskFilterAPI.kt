package com.josense.inf.topic.uirender.blur


import android.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.josense.inf.R
import kotlin.math.roundToInt

@Composable
fun ImageInnerBlurExample() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier.padding(32.dp)
                .fillMaxWidth()
        ) {
            val parentWidth = maxWidth
            val parentHeight = maxHeight
            // 1. 加载你的图片资源
            val imageBitmap = ImageBitmap.imageResource(id = R.drawable.android_studio_quail)
            val density = LocalDensity.current

            Canvas(modifier = Modifier.size(parentWidth)) {
                drawIntoCanvas { canvas ->
                    val width = with(density) { parentWidth.toPx() }
                    val blurRadius = with(density) { 4.dp.toPx() }
                    val blurOffsetY = with(density) { 2.dp.toPx() }
                    val height = width * imageBitmap.height / imageBitmap.width
                    // 3. 使用混合模式，在图片内边缘绘制一层向内扩散的模糊黑边（模拟 Inner 模糊）
                    val innerShadowPaint = Paint().apply {
                        blendMode = BlendMode.SrcAtop // 确保阴影只绘制在图片内部
                    }.nativePaint.apply {
                        color = android.graphics.Color.BLACK
                        // 通过设置阴影层，让边缘向内产生 40px 的模糊扩散
                        setShadowLayer(blurRadius, 0f, blurOffsetY, Color.argb(25, 0, 0, 0))
                    }

                    // 4. 沿着图片边界绘制，使其内发光/内模糊生效
                    canvas.nativeCanvas.drawRect(
                        0f, 0f, width, height,
                        innerShadowPaint
                    )

                    // 2. 绘制底层图片
                    canvas.drawImageRect(imageBitmap, dstSize = IntSize(width.roundToInt(), height.roundToInt()), paint = Paint())
                }
            }
        }
    }
}



@Composable
fun BlurMaskFilterExample() {
    Canvas(modifier = Modifier.size(200.dp)) {
        drawIntoCanvas { canvas ->
            // 1. 创建 Compose 的 Paint 对象
            val composePaint = Paint()

            // 2. 通过 .nativePaint 拿到 Android 原生的 Paint 并配置
            val nativePaint = composePaint.nativePaint.apply {
                isAntiAlias = true
                color = android.graphics.Color.RED

                // 设置原生的 BlurMaskFilter
                maskFilter = android.graphics.BlurMaskFilter(
                    50f,
                    android.graphics.BlurMaskFilter.Blur.NORMAL
                )
            }

            // 3. 用原生的 canvas 绘制
            canvas.nativeCanvas.drawCircle(
                size.width / 2,
                size.height / 2,
                100f,
                nativePaint
            )
        }
    }
}
