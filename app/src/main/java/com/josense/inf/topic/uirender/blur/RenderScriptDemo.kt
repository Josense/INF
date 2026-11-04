package com.josense.inf.topic.uirender.blur

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.josense.inf.R

@Composable
fun RenderScriptDemo() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.android_studio_quail),
                contentDescription = "Blurred Image",
                modifier = Modifier
                    .size(300.dp)
                    .graphicsLayer {
                        // 必须进行 API 版本检查，RenderEffect 仅支持 API 31+
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val frameworkRenderEffect = android.graphics.RenderEffect.createBlurEffect(
                                20f.dp.toPx(), // radiusX
                                20f.dp.toPx(), // radiusY
                                android.graphics.Shader.TileMode.CLAMP
                            )
                            // 将 Android 原生的 RenderEffect 转换为 Compose 可用的格式
                            this.renderEffect = frameworkRenderEffect.asComposeRenderEffect()
                        }
                    }
            )
        }
    }
}