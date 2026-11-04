package com.josense.inf.topic.uirender.blur

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

@Composable
fun FigmaLogoWithShadows() {
    Box(
        modifier = Modifier
            .background(Color.White)
            .padding(32.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 201.dp, height = 224.dp)

                // 1. 外阴影：画在绿色笔画后面。
                .dropShadow(
                    shape = FigmaLineShape,
                    shadow = Shadow(
                        radius = 6.dp,
                        offset = DpOffset(4.dp, 6.dp),
                        color = Color(0xFF008F48).copy(alpha = 0.28f)
                    )
                )

                // 2. 图形本身：填充的是展开后的笔画轮廓。
                .background(
                    color = Color(0xFF0EAB59),
                    shape = FigmaLineShape
                )

                // 3. 内阴影：出现在绿色笔画内部。
                .innerShadow(
                    shape = FigmaLineShape,
                    shadow = Shadow(
                        radius = 2.dp,
                        spread = 0.dp,
                        offset = DpOffset(1.dp, 1.dp),
                        color = Color.Black.copy(alpha = 0.22f)
                    )
                )
        )
    }
}