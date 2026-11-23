package com.josense.inf.topic.compose.remote.basicusage

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException

/**
 * 普通 Compose 页面：请求 Mock 数据，并承载播放器。
 */
@Composable
fun RemoteComposeMockDemo() {
    val context = LocalContext.current

    var requestId by remember { mutableIntStateOf(0) }
    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(context, requestId) {
        loading = true
        error = null

        try {
            bytes = MockRemoteUiBackend.fetchUi(
                context = context,
                requestId = requestId,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: e.javaClass.simpleName
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Remote Compose 本地 Mock")

        bytes?.let { documentBytes ->
            MockDocumentPlayer(
                bytes = documentBytes,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                onAction = { id, metadata ->
                    when (id) {
                        10001 -> {
                            Log.d("RemoteUI", "点击商品：$metadata")

                            // 在这里执行你自己的业务逻辑：
                            // viewModel.loadProduct(metadata)
                            // navController.navigate(...)
                        }
                    }
                },
            )

            Text("文档大小：${documentBytes.size} bytes")
        }

        if (loading) {
            Text("正在请求 Mock 后端…")
        }

        error?.let {
            Text("加载失败：$it")
        }

        Button(
            enabled = !loading,
            onClick = { requestId++ },
        ) {
            Text("刷新远程 UI")
        }
    }
}