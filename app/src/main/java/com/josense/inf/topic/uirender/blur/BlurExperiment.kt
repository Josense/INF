package com.josense.inf.topic.uirender.blur

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.topic.uirender.blur.shadowview.ShadowGallery
import com.swmansion.enriched.markdown.compose.EnrichedMarkdownText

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
            EnrichedMarkdownText(
                markdown = """
                    ### Compose 原生 Box-Shadow 效果
                """.trimIndent()
            )
        }
        item {
            FigmaLogoWithShadows()
        }

        item {
            EnrichedMarkdownText(
                markdown = """
                    ### XML View 中复刻效果
                """.trimIndent()
            )
        }
        item {
            ShadowGallery()
        }

        item {
            ComposeBlurDemo()
        }
        item {
            RenderScriptDemo()
        }
    }
}