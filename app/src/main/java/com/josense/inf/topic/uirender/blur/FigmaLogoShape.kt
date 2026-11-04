package com.josense.inf.topic.uirender.blur

import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

object FigmaLineShape : Shape {

    // 在 SVG 的 402 × 448 坐标系中创建笔画填充轮廓。
    private val strokeOutline: AndroidPath by lazy {
        val centerLine = PathParser()
            .parsePathString(
                """
                M111.5 50
                H212.5
                A50.5 50.5 0 0 1 212.5 151
                H111.5
                A50.5 50.5 0 0 1 111.5 50
                Z

                M162 151
                H111.5
                A50.5 50.5 0 0 0 111.5 252
                H162

                M162 50
                V302.5
                A50.5 50.5 0 1 1 111.5 252

                M263 201.5
                A50.5 50.5 0 1 1 162 201.5
                A50.5 50.5 0 1 1 263 201.5
                Z
                """.trimIndent()
            )
            .toPath()

        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            style = AndroidPaint.Style.STROKE
            strokeWidth = 20f
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }

        AndroidPath().also { result ->
            paint.getFillPath(centerLine.asAndroidPath(), result)
        }
    }

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        // 保持 SVG 比例，不把图形拉伸变形。
        val scale = minOf(
            size.width / 402f,
            size.height / 448f
        )

        val dx = (size.width - 402f * scale) / 2f
        val dy = (size.height - 448f * scale) / 2f

        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }

        // 复制后变换，不修改共享的原始轮廓。
        val path = AndroidPath(strokeOutline).apply {
            transform(matrix)
        }

        return Outline.Generic(path.asComposePath())
    }
}