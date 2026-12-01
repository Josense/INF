package com.josense.inf.data.tools

import com.josense.inf.tools.activitydetect.activityDetectTool
import com.josense.inf.tools.network.networkTool
import com.josense.inf.tools.windowparams.windowParamsDetectTool

val tools = mapOf(
    networkTool.id to networkTool,
    activityDetectTool.id to activityDetectTool,
    windowParamsDetectTool.id to windowParamsDetectTool,
)
