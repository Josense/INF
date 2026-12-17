package com.josense.inf.ui.exposure

import android.graphics.Rect
import android.view.View
import android.view.ViewTreeObserver
import androidx.annotation.MainThread
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView

/**
 * 在绘制前检查卡片可见面积。threshold 取 0..1，0 表示露出任意正面积。
 * itemKey 根据整个 RecyclerView 的 adapter position 返回稳定业务 ID，返回 null 跳过该项。
 * 列表连续可见期间同一 ID 只回调一次，滚出再滚回、换绑或移动位置不会重置。
 * 页面停止、列表不可见或脱离窗口时结束这一轮。可提前调用 close() 取消监听。
 */
@MainThread
fun <K : Any> RecyclerView.trackExposures(
    owner: LifecycleOwner,
    threshold: Float = 0.5f,
    itemKey: (position: Int) -> K?,
    onExposure: (key: K, position: Int, visibleRatio: Float) -> Unit,
): AutoCloseable {
    val tracker = ExposureTracker(this, owner, threshold, itemKey, onExposure)
    owner.lifecycle.addObserver(tracker)
    return tracker
}

private class ExposureTracker<K : Any>(
    private val list: RecyclerView,
    private val owner: LifecycleOwner,
    threshold: Float,
    private val itemKey: (Int) -> K?,
    private val onExposure: (K, Int, Float) -> Unit,
) : DefaultLifecycleObserver, View.OnAttachStateChangeListener,
    ViewTreeObserver.OnPreDrawListener, AutoCloseable {

    private val session = ExposureSession<K>(threshold)
    private val visibleRect = Rect()
    private var tree: ViewTreeObserver? = null

    override fun onStart(owner: LifecycleOwner) {
        list.addOnAttachStateChangeListener(this)
        if (list.isAttachedToWindow) observeDraws()
    }

    override fun onStop(owner: LifecycleOwner) {
        list.removeOnAttachStateChangeListener(this)
        stopObservingDraws()
    }

    override fun onViewAttachedToWindow(view: View) = observeDraws()

    override fun onViewDetachedFromWindow(view: View) = stopObservingDraws()

    private fun observeDraws() {
        tree = list.viewTreeObserver.also { it.addOnPreDrawListener(this) }
        list.invalidate()
    }

    private fun stopObservingDraws() {
        tree?.takeIf { it.isAlive }?.removeOnPreDrawListener(this)
        tree = null
        session.reset()
    }

    override fun close() {
        owner.lifecycle.removeObserver(this)
        list.removeOnAttachStateChangeListener(this)
        stopObservingDraws()
    }

    override fun onPreDraw(): Boolean {
        if (tree == null) return true
        if (!list.isShown || list.windowVisibility != View.VISIBLE ||
            list.hasTransparentAncestorOrSelf() || !list.getLocalVisibleRect(visibleRect)
        ) {
            session.reset()
            return true
        }

        // 只遍历已挂载的子 View。首次布局、异步提交、滚动和布局动画都经过这里。
        for (index in 0 until list.childCount) {
            val card = list.getChildAt(index)
            if (card.visibility != View.VISIBLE || card.alpha <= 0f) continue
            val position = list.getChildAdapterPosition(card)
            if (position == RecyclerView.NO_POSITION) continue
            val key = itemKey(position) ?: continue
            if (session.hasReported(key) || !card.getLocalVisibleRect(visibleRect)) continue

            val ratio = session.record(
                key,
                visibleArea = visibleRect.width().toLong() * visibleRect.height(),
                totalArea = card.width.toLong() * card.height,
            ) ?: continue
            onExposure(key, position, ratio)
            if (tree == null) break
        }
        return true
    }

    private fun View.hasTransparentAncestorOrSelf(): Boolean {
        var current: View? = this
        while (current != null) {
            if (current.alpha <= 0f) return true
            current = current.parent as? View
        }
        return false
    }
}
