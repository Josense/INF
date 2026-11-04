package com.josense.inf.topic.uirender.blur.shadowview.drop

import android.content.Context
import android.text.Layout
import android.util.AttributeSet
import android.widget.FrameLayout

class DropShadowLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
): FrameLayout(context, attrs, defStyleAttr, defStyleRes) {
    val shadow: DropShadowSpec = DropShadowSpec()


    init {

        setLayerType(LAYER_TYPE_SOFTWARE, null)

    }
}