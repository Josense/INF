package com.josense.inf.topic.uirender.custom_view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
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
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic


val CustomViewExperiment = Experiment(
    id = "custom_view",
    name = "自定义 View 实验",
    description = "Measure / Layout / Draw",
    page = ::CustomViewExperimentPage,
    topic = ExperimentTopic.UiSystem,
)

@Composable
fun CustomViewExperimentPage() {
    Column {
        FrameProgressDemo()

        Box(modifier = Modifier.width(500.dp).height(500.dp)) {
            AndroidView(factory = { context ->
                AnimatedCircleView(
                    context = context
                )
            }, modifier = Modifier.wrapContentHeight().fillMaxWidth())
        }

        AndroidView(factory = { context ->
            AnimatedCircleView(context = context)
        }, modifier = Modifier.wrapContentHeight().fillMaxWidth())
    }

}
