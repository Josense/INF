package com.josense.inf.topic.compose.a2ui.basicusage

import android.util.Log
import androidx.a2ui.compose.runtime.A2uiMessageParser
import androidx.a2ui.compose.ui.A2uiMessageProcessor
import androidx.a2ui.model.processor.processInput
import androidx.a2ui.model.protocol.A2uiClientErrorMessage
import androidx.a2ui.model.protocol.A2uiClientEventMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AgentUiViewModel : ViewModel() {
    private val parser = A2uiMessageParser()

    private val processor = A2uiMessageProcessor(
        catalogs = listOf(basicCatalog),
    )

    val surfaces = processor.activeSurfaces

    init {
        viewModelScope.launch(Dispatchers.Default) {
            processor.collectMessages()
        }

        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            processor.outboundEvents.collect { event ->
                // 将事件交给你的网络层，发送至 Agent 后端
                // 事件可能包括用户操作和处理错误
                // mock
                when (event) {
                    is A2uiClientEventMessage -> {
                        if (
                            event.surfaceId == "mock_demo" &&
                            event.type == "confirm"
                        ) {
                            mockReceive(
                                """
                            {
                              "version": "v0.9",
                              "updateDataModel": {
                                "surfaceId": "mock_demo",
                                "path": "/status",
                                "value": "操作成功：已收到你的确认！"
                              }
                            }
                            """
                            )
                        }
                    }

                    is A2uiClientErrorMessage -> {
                        // 错误只记录，避免错误触发回复、回复又触发错误的循环。
                        Log.e(
                            "A2UI",
                            "surface=${event.surfaceId}, " +
                                    "code=${event.code}, message=${event.message}"
                        )
                    }
                }
            }
        }

        showMockUi()
    }

    private fun showMockUi() {
        // 每个 ViewModel 实例只调用一次，避免重复创建相同 surface。
        mockReceive(
            """
        {
          "version": "v0.9",
          "createSurface": {
            "surfaceId": "mock_demo",
            "catalogId": "https://a2ui.org/specification/v0_9/catalogs/basic/catalog.json"
          }
        }
        """
        )

        // 先填充数据，供 Text 绑定。
        mockReceive(
            """
        {
          "version": "v0.9",
          "updateDataModel": {
            "surfaceId": "mock_demo",
            "path": "/",
            "value": {
              "status": "这张卡片由本地 mock 后端生成，请点击确认。"
            }
          }
        }
        """
        )

        // 再定义组件结构。
        mockReceive(
            """
        {
          "version": "v0.9",
          "updateComponents": {
            "surfaceId": "mock_demo",
            "components": [
              {
                "id": "root",
                "component": "Card",
                "child": "content"
              },
              {
                "id": "content",
                "component": "Column",
                "children": ["title", "status", "confirm_button"]
              },
              {
                "id": "title",
                "component": "Text",
                "text": "A2UI Mock Demo",
                "variant": "h2"
              },
              {
                "id": "status",
                "component": "Text",
                "text": {"path": "/status"}
              },
              {
                "id": "confirm_button",
                "component": "Button",
                "child": "confirm_label",
                "action": {
                  "event": {
                    "name": "confirm",
                    "context": {}
                  }
                }
              },
              {
                "id": "confirm_label",
                "component": "Text",
                "text": "确认"
              }
            ]
          }
        }
        """
        )
    }

    private fun mockReceive(json: String) {
        processor.processInput(parser, json.trimIndent())
    }
}