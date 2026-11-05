package com.josense.inf.topic.uirender.scroll

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.core.view.NestedScrollingChild3
import androidx.core.view.NestedScrollingChildHelper
import androidx.core.view.ViewCompat
import kotlin.math.abs
import kotlin.math.roundToInt

class NestedScrollChildLayout  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs), NestedScrollingChild3 {

    private val childHelper = NestedScrollingChildHelper(this).apply {
        isNestedScrollingEnabled = true
    }

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    private var lastY = 0f
    private var dragging = false

    private val preConsumed = IntArray(2)
    private val postConsumed = IntArray(2)
    private val windowOffset = IntArray(2)

    private val maxScrollY: Int
        get() {
            val content = getChildAt(0) ?: return 0
            val params = content.layoutParams as MarginLayoutParams

            val contentHeight = content.measuredHeight +
                    params.topMargin + params.bottomMargin

            val viewportHeight = (height - paddingTop - paddingBottom)
                .coerceAtLeast(0)

            return (contentHeight - viewportHeight).coerceAtLeast(0)
        }

    override fun onFinishInflate() {
        super.onFinishInflate()

        require(childCount == 1) {
            "DemoScrollChild requires exactly one direct child"
        }
    }

    // 外部容器决定本 View 的可视高度。
    // 内部内容按完整高度测量，允许超过可视区域。
    override fun measureChildWithMargins(
        child: View,
        parentWidthMeasureSpec: Int,
        widthUsed: Int,
        parentHeightMeasureSpec: Int,
        heightUsed: Int
    ) {
        val params = child.layoutParams as MarginLayoutParams

        val childWidthSpec = getChildMeasureSpec(
            parentWidthMeasureSpec,
            paddingLeft + paddingRight +
                    params.leftMargin + params.rightMargin + widthUsed,
            params.width
        )

        val childHeightSpec = getChildMeasureSpec(
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
            0,
            params.height
        )

        child.measure(childWidthSpec, childHeightSpec)
    }

    override fun onLayout(
        changed: Boolean,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ) {
        super.onLayout(changed, left, top, right, bottom)

        // 内容或可视区域尺寸改变后，保证滚动位置仍然合法。
        scrollTo(0, scrollY.coerceIn(0, maxScrollY))
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                beginGesture(event.y)
            }

            MotionEvent.ACTION_MOVE -> {
                if (dragging) return true

                if (abs(lastY - event.y) > touchSlop) {
                    // onTouchEvent 会开始拖动并扣除 touchSlop。
                    return true
                }
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                finishGesture()
            }
        }

        return false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                beginGesture(event.y)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                var deltaY = lastY - event.y

                if (!dragging) {
                    if (abs(deltaY) <= touchSlop) return true

                    dragging = true
                    parent?.requestDisallowInterceptTouchEvent(true)

                    // 消除从点击判断切换到拖动时的跳跃。
                    deltaY -= if (deltaY > 0) {
                        touchSlop.toFloat()
                    } else {
                        -touchSlop.toFloat()
                    }
                }

                val dy = deltaY.roundToInt()
                lastY = event.y

                scrollWithParents(dy)
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!dragging) performClick()
                finishGesture()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                finishGesture()
                return true
            }
        }

        return true
    }

    private fun beginGesture(y: Float) {
        lastY = y
        dragging = false

        startNestedScroll(
            ViewCompat.SCROLL_AXIS_VERTICAL,
            ViewCompat.TYPE_TOUCH
        )
    }

    private fun finishGesture() {
        dragging = false
        stopNestedScroll(ViewCompat.TYPE_TOUCH)
        parent?.requestDisallowInterceptTouchEvent(false)
    }

    private fun scrollWithParents(dy: Int) {
        // 1. 父端预消费。
        preConsumed.fill(0)
        windowOffset.fill(0)

        dispatchNestedPreScroll(
            0,
            dy,
            preConsumed,
            windowOffset,
            ViewCompat.TYPE_TOUCH
        )

        // 父端可能改变了本 View 在窗口中的位置。
        lastY -= windowOffset[1]

        val remainingY = dy - preConsumed[1]

        // 2. 子端尝试消费剩余距离。
        val oldScrollY = scrollY
        val newScrollY = (oldScrollY + remainingY)
            .coerceIn(0, maxScrollY)

        scrollTo(0, newScrollY)

        // 实际消费量取决于边界限制后的滚动结果。
        val dyConsumed = scrollY - oldScrollY
        val dyUnconsumed = remainingY - dyConsumed

        // 3. 报告子端消费结果，父端可以继续消费余量。
        postConsumed.fill(0)
        windowOffset.fill(0)

        dispatchNestedScroll(
            0,
            dyConsumed,
            0,
            dyUnconsumed,
            windowOffset,
            ViewCompat.TYPE_TOUCH,
            postConsumed
        )

        lastY -= windowOffset[1]

        val finalRemaining = dyUnconsumed - postConsumed[1]

        Log.d(
            "NestedChildDemo",
            "dy=$dy, " +
                    "parentPre=${preConsumed[1]}, " +
                    "child=$dyConsumed, " +
                    "childRemaining=$dyUnconsumed, " +
                    "parentPost=${postConsumed[1]}, " +
                    "finalRemaining=$finalRemaining"
        )
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDetachedFromWindow() {
        finishGesture()
        super.onDetachedFromWindow()
    }

    // NestedScrollingChild 接口委托

    override fun setNestedScrollingEnabled(enabled: Boolean) {
        childHelper.isNestedScrollingEnabled = enabled
    }

    override fun isNestedScrollingEnabled(): Boolean {
        return childHelper.isNestedScrollingEnabled
    }

    override fun startNestedScroll(axes: Int): Boolean {
        return childHelper.startNestedScroll(axes)
    }

    override fun stopNestedScroll() {
        childHelper.stopNestedScroll()
    }

    override fun hasNestedScrollingParent(): Boolean {
        return childHelper.hasNestedScrollingParent()
    }

    override fun dispatchNestedPreScroll(
        dx: Int,
        dy: Int,
        consumed: IntArray?,
        offsetInWindow: IntArray?
    ): Boolean {
        return childHelper.dispatchNestedPreScroll(
            dx,
            dy,
            consumed,
            offsetInWindow
        )
    }

    override fun dispatchNestedScroll(
        dxConsumed: Int,
        dyConsumed: Int,
        dxUnconsumed: Int,
        dyUnconsumed: Int,
        offsetInWindow: IntArray?
    ): Boolean {
        return childHelper.dispatchNestedScroll(
            dxConsumed,
            dyConsumed,
            dxUnconsumed,
            dyUnconsumed,
            offsetInWindow
        )
    }

    override fun dispatchNestedPreFling(
        velocityX: Float,
        velocityY: Float
    ): Boolean {
        return childHelper.dispatchNestedPreFling(velocityX, velocityY)
    }

    override fun dispatchNestedFling(
        velocityX: Float,
        velocityY: Float,
        consumed: Boolean
    ): Boolean {
        return childHelper.dispatchNestedFling(
            velocityX,
            velocityY,
            consumed
        )
    }

    // NestedScrollingChild2 接口委托

    override fun startNestedScroll(axes: Int, type: Int): Boolean {
        return childHelper.startNestedScroll(axes, type)
    }

    override fun stopNestedScroll(type: Int) {
        childHelper.stopNestedScroll(type)
    }

    override fun hasNestedScrollingParent(type: Int): Boolean {
        return childHelper.hasNestedScrollingParent(type)
    }

    override fun dispatchNestedPreScroll(
        dx: Int,
        dy: Int,
        consumed: IntArray?,
        offsetInWindow: IntArray?,
        type: Int
    ): Boolean {
        return childHelper.dispatchNestedPreScroll(
            dx,
            dy,
            consumed,
            offsetInWindow,
            type
        )
    }

    override fun dispatchNestedScroll(
        dxConsumed: Int,
        dyConsumed: Int,
        dxUnconsumed: Int,
        dyUnconsumed: Int,
        offsetInWindow: IntArray?,
        type: Int
    ): Boolean {
        return childHelper.dispatchNestedScroll(
            dxConsumed,
            dyConsumed,
            dxUnconsumed,
            dyUnconsumed,
            offsetInWindow,
            type
        )
    }

    // NestedScrollingChild3 接口委托

    override fun dispatchNestedScroll(
        dxConsumed: Int,
        dyConsumed: Int,
        dxUnconsumed: Int,
        dyUnconsumed: Int,
        offsetInWindow: IntArray?,
        type: Int,
        consumed: IntArray
    ) {
        childHelper.dispatchNestedScroll(
            dxConsumed,
            dyConsumed,
            dxUnconsumed,
            dyUnconsumed,
            offsetInWindow,
            type,
            consumed
        )
    }
}