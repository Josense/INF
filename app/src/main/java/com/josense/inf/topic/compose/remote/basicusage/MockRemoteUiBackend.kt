package com.josense.inf.topic.compose.remote.basicusage

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.remote.creation.compose.action.hostAction
import androidx.compose.remote.creation.compose.action.valueChangeAction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.remote.creation.compose.capture.captureSingleRemoteDocument
import androidx.compose.remote.creation.compose.capture.createCreationDisplayInfo
import androidx.compose.remote.creation.compose.layout.RemoteAlignment
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteText
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.background
import androidx.compose.remote.creation.compose.modifier.clickable
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.state.MutableRemoteBoolean
import androidx.compose.remote.creation.compose.state.rc
import androidx.compose.remote.creation.compose.state.rs
import androidx.compose.remote.player.core.RemoteDocument
import androidx.compose.remote.player.view.RemoteComposePlayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * 本地 Mock 后端：
 * 根据请求参数生成不同的 UI，返回序列化文档。
 *
 * 这里使用 Android 的录制接口，仅模拟后端返回结果。
 */
object MockRemoteUiBackend {

    suspend fun fetchUi(
        context: Context,
        requestId: Int,
    ): ByteArray {
        delay(500) // 模拟网络耗时

        val title = if (requestId % 2 == 0) {
            "Mock UI：欢迎使用 Remote Compose"
        } else {
            "Mock UI：已收到第 $requestId 次刷新"
        }

        val background = if (requestId % 2 == 0) {
            Color(0xFF1565C0)
        } else {
            Color(0xFF2E7D32)
        }

        val displayInfo = createCreationDisplayInfo(
            context = context,
            size = Size(width = 1000f, height = 500f),
        )

        val document = captureSingleRemoteDocument(
            context = context,
            creationDisplayInfo = displayInfo,
        ) {
            val selected = remember { MutableRemoteBoolean(false) }

            RemoteBox(
                modifier = RemoteModifier
                    .fillMaxSize()
                    .background(
                        selected.select(
                            Color(0xFF2E7D32).rc,
                            Color(0xFF1565C0).rc,
                        )
                    )
                    .clickable(
                    hostAction(
                            id = 10001,
                            metadata = "product_123".rs,
                        )
                    ),
                contentAlignment = RemoteAlignment.Center,
            ) {
                RemoteText(
                    text = selected.select(
                        "已选中，点击取消".rs,
                        "未选中，点击选择".rs,
                    ),
                    color = Color.White.rc,
                )
            }
        }

        return document.bytes
    }
}

