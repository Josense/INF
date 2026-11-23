package com.josense.inf.topic.compose.remote.basicusage

import android.annotation.SuppressLint
import androidx.compose.remote.player.core.RemoteDocument
import androidx.compose.remote.player.view.RemoteComposePlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * 实验用播放器。
 * 仅在收到新字节数组时解析、加载文档。
 */
@SuppressLint("RestrictedApi")
@Composable
fun MockDocumentPlayer(
    bytes: ByteArray,
    modifier: Modifier = Modifier,
    onAction: (Int, String?) -> Unit = { _, _ -> },
) {
    val currentOnAction by rememberUpdatedState(onAction)

    val document = remember(bytes) {
        RemoteDocument(bytes)
    }

    // 每份新文档创建对应播放器，避免重复注册监听。
    key(document) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                RemoteComposePlayer(context).apply {
                    setDocument(document)

                    // 必须在加载文档后注册。
                    addIdActionListener { id, metadata ->
                        currentOnAction(id, metadata)
                    }
                }
            },
        )
    }
}