package com.josense.inf.topic.uirender.scroll

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.NestedScrollingParent3
import androidx.core.view.NestedScrollingParentHelper
import androidx.core.view.ViewCompat

class CollapsingHeaderLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs), NestedScrollingParent3 {

    private val parentHelper = NestedScrollingParentHelper(this)
    private val header get() = getChildAt(0)
    private val list get() = getChildAt(1)

    // 已收起的像素数，取值为 0..header.height
    private var collapsedPx = 0

    override fun onLayout(
        changed: Boolean, left: Int, top: Int, right: Int, bottom: Int
    ) {
        super.onLayout(changed, left, top, right, bottom)
        collapsedPx = collapsedPx.coerceIn(0, header.height)
        updatePositions()
    }

    private fun updatePositions() {
        header.translationY = -collapsedPx.toFloat()
        list.translationY = (header.height - collapsedPx).toFloat()
    }

    // 列表发起嵌套滑动时，父容器决定是否参加。
    override fun onStartNestedScroll(
        child: View, target: View, axes: Int, type: Int
    ): Boolean {
        return target === list && (axes and ViewCompat.SCROLL_AXIS_VERTICAL) != 0
    }

    override fun onNestedScrollAccepted(
        child: View, target: View, axes: Int, type: Int
    ) {
        parentHelper.onNestedScrollAccepted(child, target, axes, type)
    }

    // 列表自己滚之前，会先给父容器一次消费机会。
    override fun onNestedPreScroll(
        target: View, dx: Int, dy: Int, consumed: IntArray, type: Int
    ) {
        if (dy <= 0) return

        val available = header.height - collapsedPx
        val used = minOf(dy, available)
        collapsedPx += used
        updatePositions()

        consumed[1] = used
        Log.d("NestedDemo", "dy=$dy  header=$used  leftForList=${dy - used}")
    }

    // 列表自己滚完后回调。第一版只观察，不追加消费。
    override fun onNestedScroll(
        target: View, dxConsumed: Int, dyConsumed: Int,
        dxUnconsumed: Int, dyUnconsumed: Int, type: Int, consumed: IntArray
    ) {
        Log.d("NestedDemo", "listUsed=$dyConsumed  leftAfterList=$dyUnconsumed")
        if (dyUnconsumed >= 0) return
        val available = collapsedPx
        val used = minOf(-dyUnconsumed, available)
        collapsedPx -= used
        updatePositions()
        consumed[1] = -used

    }

    override fun onStopNestedScroll(target: View, type: Int) {
        parentHelper.onStopNestedScroll(target, type)
    }

    override fun getNestedScrollAxes(): Int = parentHelper.nestedScrollAxes

    // Parent2 的重载。这个练习的后置回调只记录日志。
    override fun onNestedScroll(
        target: View, dxConsumed: Int, dyConsumed: Int,
        dxUnconsumed: Int, dyUnconsumed: Int, type: Int
    ) {
        Log.d("NestedDemo", "listUsed=$dyConsumed  leftAfterList=$dyUnconsumed")
    }
}