package com.josense.inf.ui.exposure

import android.graphics.Rect
import android.view.View
import androidx.annotation.MainThread
import androidx.core.view.OneShotPreDrawListener
import androidx.core.view.doOnPreDraw
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView

/**
 * 按列表事件检查卡片可见面积。threshold 取 0..1，0 表示露出任意正面积。
 * itemKey 返回稳定业务 ID 或 null（跳过），列表连续可见期间每个 ID 只回调一次。
 * 同一帧内的事件合并到一次绘制前回调，不主动请求重绘。
 * 普通 RecyclerView 支持滚动、布局及生命周期事件。需要监听自身或祖先显隐时使用 [ExposureRecyclerView]。
 * 仅由外层滚动或属性动画引起的可见区域变化不会触发检查。
 */
@MainThread
fun <K : Any> RecyclerView.trackExposuresOnEvents(
    owner: LifecycleOwner,
    threshold: Float = 0.5f,
    itemKey: (position: Int) -> K?,
    onExposure: (key: K, position: Int, visibleRatio: Float) -> Unit,
): AutoCloseable {
    val tracker = EventExposureTracker(this, owner, threshold, itemKey, onExposure)
    owner.lifecycle.addObserver(tracker)
    return tracker
}

private class EventExposureTracker<K : Any>(
    private val list: RecyclerView,
    private val owner: LifecycleOwner,
    private val threshold: Float,
    private val itemKey: (Int) -> K?,
    private val onExposure: (K, Int, Float) -> Unit,
) : DefaultLifecycleObserver, View.OnAttachStateChangeListener,
    RecyclerView.OnChildAttachStateChangeListener, AutoCloseable {

    init {
        require(threshold in 0f..1f) { "Exposure threshold must be in [0, 1]" }
    }

    private val reported = mutableSetOf<K>()
    private val visibleRect = Rect()
    private var observing = false
    private var pending: OneShotPreDrawListener? = null
    private var waitingFor: RecyclerView.ItemAnimator? = null

    private val scrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) = scheduleCheck()
    }
    private val layoutListener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
        scheduleCheck()
    }

    override fun onStart(owner: LifecycleOwner) {
        list.addOnAttachStateChangeListener(this)
        if (list.isAttachedToWindow) startObserving()
    }

    override fun onStop(owner: LifecycleOwner) = unbind()

    override fun close() {
        owner.lifecycle.removeObserver(this)
        unbind()
    }

    private fun unbind() {
        list.removeOnAttachStateChangeListener(this)
        stopObserving()
    }

    override fun onViewAttachedToWindow(view: View) = startObserving()

    override fun onViewDetachedFromWindow(view: View) = stopObserving()

    private fun startObserving() {
        if (observing) return
        observing = true
        list.addOnScrollListener(scrollListener)
        list.addOnChildAttachStateChangeListener(this)
        list.addOnLayoutChangeListener(layoutListener)
        (list as? ExposureRecyclerView)?.onVisibilityEvent = ::scheduleCheck
        if (list.isLaidOut && !list.isLayoutRequested && list.windowVisibility == View.VISIBLE) {
            checkAfterLayout()
        } else {
            scheduleCheck()
        }
    }

    private fun stopObserving() {
        if (!observing) return
        observing = false
        list.removeOnScrollListener(scrollListener)
        list.removeOnChildAttachStateChangeListener(this)
        list.removeOnLayoutChangeListener(layoutListener)
        (list as? ExposureRecyclerView)?.onVisibilityEvent = null
        pending?.removeListener()
        pending = null
        waitingFor = null
        reported.clear()
    }

    override fun onChildViewAttachedToWindow(view: View) = scheduleCheck()

    override fun onChildViewDetachedFromWindow(view: View) = Unit

    private fun scheduleCheck() {
        if (!observing || pending != null) return
        pending = list.doOnPreDraw {
            pending = null
            checkAfterLayout()
        }
    }

    private fun checkAfterLayout() {
        // 默认插入动画开始时卡片可能完全透明，结束后补查一次。
        val animator = list.itemAnimator
        if (animator != null && animator !== waitingFor && animator.isRunning) {
            waitingFor = animator
            animator.isRunning {
                if (waitingFor === animator) {
                    waitingFor = null
                    checkExposures()
                }
            }
        }
        checkExposures()
    }

    private fun checkExposures() {
        if (!observing) return
        if (!isListVisible()) {
            reported.clear()
            return
        }

        for (index in 0 until list.childCount) {
            val card = list.getChildAt(index)
            if (card.visibility != View.VISIBLE || card.alpha <= 0f) continue
            val position = list.getChildAdapterPosition(card)
            if (position == RecyclerView.NO_POSITION) continue
            val key = itemKey(position) ?: continue
            if (key in reported) continue

            val ratio = visibleRatio(card)
            if (ratio <= 0f || ratio < threshold) continue
            reported.add(key)
            onExposure(key, position, ratio)
            if (!observing) return
        }
    }

    private fun isListVisible(): Boolean {
        if (!list.isShown || list.windowVisibility != View.VISIBLE) return false
        var current: View? = list
        while (current != null) {
            if (current.alpha <= 0f) return false
            current = current.parent as? View
        }
        return list.getLocalVisibleRect(visibleRect)
    }

    private fun visibleRatio(card: View): Float {
        if (!card.getLocalVisibleRect(visibleRect)) return 0f
        val total = card.width.toLong() * card.height
        if (total <= 0) return 0f
        val visible = visibleRect.width().toLong() * visibleRect.height()
        return (visible.toFloat() / total).coerceIn(0f, 1f)
    }
}
