package com.josense.inf.ui.exposure

import android.content.Context
import android.util.AttributeSet
import androidx.recyclerview.widget.RecyclerView

/** 为事件驱动曝光补充列表及其祖先的显隐通知，覆盖不触发布局的 INVISIBLE 切换。 */
class ExposureRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = androidx.recyclerview.R.attr.recyclerViewStyle,
) : RecyclerView(context, attrs, defStyleAttr) {

    internal var onVisibilityEvent: (() -> Unit)? = null

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        onVisibilityEvent?.invoke()
    }
}
