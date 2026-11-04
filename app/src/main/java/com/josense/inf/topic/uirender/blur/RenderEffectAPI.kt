package com.josense.inf.topic.uirender.blur

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.josense.inf.R
import com.swmansion.enriched.markdown.compose.EnrichedMarkdownText

@Composable
fun ComposeBlurDemo() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        var radii by remember { mutableStateOf(0F to 0F) }
        var selectedIndex by remember { mutableIntStateOf(0) }
        val options = listOf("Rectangle", "Circle", "Unbounded")
        EnrichedMarkdownText(
            markdown = """
                ### Compose Api
                ```kotlin
                fun Modifier.blur(
                    radiusX: Dp,
                    radiusY: Dp,
                    edgeTreatment: BlurredEdgeTreatment = BlurredEdgeTreatment.Rectangle,
                ): Modifier
                ```   
                本质上是 RenderEffect， 只有 API 31+ 才有效果
            """.trimIndent()
        )
        Box(
            modifier = Modifier.padding(16.dp).blur(
                radii.first.dp,
                radii.second.dp,
                when (selectedIndex) {
                    0 -> {
                        BlurredEdgeTreatment.Rectangle
                    }
                    1 -> {
                        BlurredEdgeTreatment(CircleShape)
                    }
                    else -> {
                        BlurredEdgeTreatment.Unbounded
                    }
                }
            )
        ) {
            Image(
                painter = painterResource(R.drawable.android_studio_quail),
                contentDescription = ""
            )
        }
        Text(
            text = "radius X: ${radii.first}"
        )
        Slider(
            value = radii.first,
            onValueChange = {
                radii = it to radii.second
            },
//            steps = 100,
            valueRange = 0F..100F
        )
        Text(
            text = "radius Y: ${radii.second}"
        )
        Slider(
            value = radii.second,
            onValueChange = {
                radii = radii.first to it
            },
//            steps = 100,
            valueRange = 0F..100F
        )
        Text(
            text = "shape:"
        )
        SingleChoiceSegmentedButtonRow {
            options.forEachIndexed { index, label ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    ),
                    onClick = { selectedIndex = index },
                    selected = index == selectedIndex,
                    label = { Text(label) }
                )
            }
        }
    }

}