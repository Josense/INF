package com.josense.inf.topic.uirender.recyclerlist

import android.content.Context
import android.util.AttributeSet
import android.util.SparseIntArray
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Recycler

/**
 * https://github.com/devunwired/recyclerview-playground/blob/master/app/src/main/java/com/example/android/recyclerplayground/layout/FixedGridLayoutManager.java#L846
 */
class FixGridLayoutManager : RecyclerView.LayoutManager() {
    companion object {
        private const val DEFAULT_COUNT = 1;

        class LayoutParams: RecyclerView.LayoutParams {
            var row: Int = 0
            var column: Int = 0
            constructor(c: Context, attrs: AttributeSet) : super(c, attrs)
            constructor(width: Int, height: Int): super(width, height)
            constructor(source: ViewGroup.MarginLayoutParams): super(source)
            constructor(source: ViewGroup.LayoutParams): super(source)
            constructor(source: RecyclerView.LayoutParams): super(source)
        }
    }
    private var mTotalColumnCount = DEFAULT_COUNT

    private var mFirstChangedPosition = 0;
    private var mChangedPositionCount = 0;

    private var mDecoratedChildWidth = 0
    private var mDecoratedChildHeight = 0

    // 布局子 View 可用的水平空间
    private val horizontalSpace: Int
        get() = width - paddingRight - paddingLeft
    // 布局子 View 可用的垂直空间
    private val verticalSpace: Int
        get() = height - paddingTop - paddingBottom
    // 布局所有子 View 需要使用多少行
    private val totalRowCount: Int
        get() {
            return if (itemCount == 0 || mTotalColumnCount == 0) {
                0
            } else {
                itemCount / mTotalColumnCount + (if (itemCount % mTotalColumnCount == 0) 0 else 1)
            }
        }
    // 布局所有子 View 需要使用多少列
    private val totalColumnCount: Int
        get() = if (itemCount < mTotalColumnCount) itemCount else mTotalColumnCount


    // 有几行是可见的
    private val mVisibleColumnCount: Int = 0
    // 有几列是可见的
    private val mVisibleRowCount: Int = 0
    // 有多少个元素可见
    private val visibleChildCount: Int
        get() = mVisibleRowCount * mVisibleColumnCount

    // 第一个可见元素的位置
    private var mFirstVisiblePosition: Int = 0
    private val firstVisibleColumn: Int
        get() = mFirstVisiblePosition % totalColumnCount
    private val firstVisibleRow: Int
        get() = mFirstVisiblePosition / totalColumnCount // + if (mFirstVisiblePosition % totalColumnCount == 0) 0 else 1
    private val lastVisibleColumn: Int
        get() = firstVisibleColumn + mVisibleColumnCount
    private val lastVisibleRow: Int
        get() = firstVisibleRow + mVisibleRowCount

    // 将布局的子 View 的 index 换算为 adapter 的 index
    private fun positionOfIndex(childIndex: Int): Int {
        val row = childIndex / mVisibleColumnCount
        val column = childIndex % mVisibleColumnCount
        return totalColumnCount * row + firstVisibleColumn + column
    }
    // 布局上第 i 个子 view 在整体所有 adapter 数据里面应该排到第几行
    private fun rowOfIndex(childIndex: Int): Int {
        // todo 另一种计算方式是 firstVisibleRow + childIndex / mVisibleColumnCount
        val position = positionOfIndex(childIndex)
        return position / totalColumnCount
    }

    private fun getGlobalColumnOfPosition(position: Int): Int {
        return position % mTotalColumnCount
    }
    private fun getGlobalRowOfPosition(position: Int): Int {
        return position / mTotalColumnCount
    }

    fun setTotalColumnCount(count: Int) {
        mTotalColumnCount = count
        requestLayout();
    }

    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        if (itemCount == 0) {
            detachAndScrapAttachedViews(recycler)
            return
        }
        if (childCount == 0 && state.isPreLayout) return
        if (state.isPreLayout.not()) {
            mFirstChangedPosition = 0
            mChangedPositionCount = 0
        }
        if (childCount == 0) { // 第一次或者是无数据时
            val scrap = recycler.getViewForPosition(0)
            addView(scrap);
            measureChildWithMargins(scrap, 0, 0)

            mDecoratedChildWidth = getDecoratedMeasuredWidth(scrap)
            mDecoratedChildHeight = getDecoratedMeasuredHeight(scrap)
            detachAndScrapView(scrap, recycler)
        }
    }

    private fun updateWindowSizing() {

    }

    private fun fillGrid(direction: Int, recycler: Recycler, state: RecyclerView.State) {
        fillGrid(direction, 0, 0, recycler, state, null)
    }

    private fun fillGrid(
        direction: Int, emptyLeft: Int, emptyTop: Int,
        recycler: RecyclerView.Recycler,
        state: RecyclerView.State,
        removedPositions: SparseIntArray?
    ) {
        // todo 关键代码
    }



    private fun layoutTempChildView(child: View, rowDelta: Int, colDelta: Int, referenceView: View) {
        // todo
    }
    private fun layoutDisappearingView(disappearingChild: View) {
        // todo
    }

    private fun layoutAppearingViews(recycler: RecyclerView.Recycler,referenceView: View, referencePosition: Int, extraCount: Int, offset: Int) {
        // todo
    }

    // adapter改变时清理所有子 view 等待重新布局
    override fun onAdapterChanged(
        oldAdapter: RecyclerView.Adapter<*>?,
        newAdapter: RecyclerView.Adapter<*>?
    ) {
        removeAllViews()
    }


    // 滚动相关
    override fun canScrollHorizontally(): Boolean = true
    override fun canScrollVertically(): Boolean = true
    override fun scrollHorizontallyBy(
        dx: Int,
        recycler: RecyclerView.Recycler?,
        state: RecyclerView.State?
    ): Int {
        // todo 这里需要重写
        return super.scrollHorizontallyBy(dx, recycler, state)
    }
    override fun scrollVerticallyBy(
        dy: Int,
        recycler: RecyclerView.Recycler?,
        state: RecyclerView.State?
    ): Int {
        // todo 这里需要重写
        return super.scrollVerticallyBy(dy, recycler, state)
    }

        override fun findViewByPosition(position: Int): View? {
        // todo 这个貌似可以不用循环
        for (i in 0 until childCount) {
            if (positionOfIndex(i) == position)
                return getChildAt(i);
        }
        return null
    }

    override fun scrollToPosition(position: Int) {
        // todo 这里需要重写
        super.scrollToPosition(position)
    }

    override fun smoothScrollToPosition(
        recyclerView: RecyclerView?,
        state: RecyclerView.State?,
        position: Int
    ) {
        // todo 这里需要重写
        super.smoothScrollToPosition(recyclerView, state, position)
    }

    override fun generateDefaultLayoutParams(): RecyclerView.LayoutParams {
        return RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }


}