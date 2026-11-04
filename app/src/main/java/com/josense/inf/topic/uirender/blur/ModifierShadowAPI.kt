package com.josense.inf.topic.uirender.blur

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@Composable
fun ModifierShadowDemo() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .height(400.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(300.dp)
                    .border(10.dp, Color.Blue)

                    .dropShadow(
                        CircleShape,
                        shadow = Shadow(
                            radius = 4.dp,
                            offset = DpOffset(0.dp, 2.dp),
                            spread = 0.dp,
                            color = Color(0x1F000000)
                        )
                    )
                    .background(Color.Yellow)
                    .innerShadow(
                        RectangleShape,
                        shadow = Shadow(
                            radius = 10.dp,
                            offset = DpOffset(2.dp, 2.dp),
                            spread = 10.dp,
                            color = Color(0xFF000000)
                        )
                    )
            )
        }
    }
}