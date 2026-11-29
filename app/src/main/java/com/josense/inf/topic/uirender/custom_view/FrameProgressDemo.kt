package com.josense.inf.topic.uirender.custom_view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState


/**
 * 帧回调的使用示例
 */
@Composable
fun FrameProgressDemo() {
    var progress by remember { mutableFloatStateOf(0.3f) }

    Column(Modifier.padding(16.dp)) {
        Text("进度：${(progress * 100).toInt()}%")

        FrameProgress(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
        )

        Slider(
            value = progress,
            onValueChange = { progress = it },
        )
    }
}


@Composable
fun FrameProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val lifecycleState by lifecycle.currentStateAsState()

    AndroidView(
        modifier = modifier,
        factory = { context ->
            FrameProgressView(context)
        },
        update = { view ->
            view.submitProgress(progress)

            if (lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
                view.start()
            } else {
                view.stop()
            }
        },
        onRelease = { view ->
            view.stop()
        },
    )
}