package com.josense.inf.data.tools

import com.josense.inf.tools.activitydetect.activityDetectTool
import com.josense.inf.tools.caspp.CSAPPTool
import com.josense.inf.tools.windowparams.windowParamsDetectTool

val tools = mapOf(
    activityDetectTool.id to activityDetectTool,
    windowParamsDetectTool.id to windowParamsDetectTool,
    CSAPPTool.id to CSAPPTool,
)
