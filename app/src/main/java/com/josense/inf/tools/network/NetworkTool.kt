package com.josense.inf.tools.network

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Wifi
import com.josense.inf.data.tools.Tool

val networkTool = Tool(
    id = "tool_network",
    name = "网络信息",
    description = "查看本机 IP 地址与当前网络",
    icon = Icons.TwoTone.Wifi,
    page = ::NetworkPage
)
