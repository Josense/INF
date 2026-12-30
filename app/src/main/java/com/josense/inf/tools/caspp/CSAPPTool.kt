package com.josense.inf.tools.caspp

import com.josense.inf.data.PageType
import com.josense.inf.data.tools.Tool
import com.josense.inf.tools.activitydetect.ActivityDetectPage

val CSAPPTool = Tool(
    id = "tool_csapp",
    name = "CSAPP",
    description = "记录 CSAPP 中的各种概念在 Android 上的对应物",
    pageType = PageType.Compose,
    page = ::CSAPPPage
)