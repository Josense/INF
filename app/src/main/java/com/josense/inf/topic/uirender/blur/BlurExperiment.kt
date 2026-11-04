package com.josense.inf.topic.uirender.blur

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.topic.uirender.blur.shadowview.ShadowGallery

val BlurExperiment = Experiment(
    id = "ui_system_blur_effect",
    name = "模糊效果实验",
    description = "模糊效果",
    page = ::BlurDemo,
    topic = ExperimentTopic.UiSystem,
)

@Composable
fun BlurDemo() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),

    ) {
        item {
            ComposeBlurDemo()
        }
        item {
            FigmaLogoWithShadows()
        }

        item {
            ShadowGallery()
        }
    }
}