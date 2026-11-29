package com.josense.inf.topic.uirender.custom_view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.Choreographer
import android.view.View

/**
 * 帧回调的使用示例
 */
class FrameProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
    }

    // 后台线程可以通过 submitProgress 更新
    @Volatile
    private var latestProgress = 0f

    // 只在主线程读写
    private var displayedProgress = 0f
    private var running = false
    private var choreographer: Choreographer? = null

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return

            val next = latestProgress
            if (next != displayedProgress) {
                displayedProgress = next
                invalidate()
            }

            // 注册下一帧；不会在这里递归执行
            choreographer?.postFrameCallback(this)
        }
    }

    fun submitProgress(value: Float) {
        latestProgress = value.coerceIn(0f, 1f)
    }

    // 在主线程调用，例如 Activity.onResume()
    fun start() {
        if (running) return
        running = true

        choreographer = Choreographer.getInstance()
        choreographer?.postFrameCallback(frameCallback)
    }

    // 在主线程调用，例如 Activity.onPause()
    fun stop() {
        running = false
        choreographer?.removeFrameCallback(frameCallback)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(
            0f,
            0f,
            width * displayedProgress,
            height.toFloat(),
            paint,
        )
    }

    override fun onDetachedFromWindow() {
        stop()
        super.onDetachedFromWindow()
    }
}