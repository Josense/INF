package com.josense.inf.topic.uirender.scroll

import com.josense.inf.data.PageType
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val TouchExperiment = Experiment(
    id = "ui_system_touch_framework",
    name = "触摸手势",
    description = "用户交互",
    pageType = PageType.Activity,
    activity = GestureDemoActivity::class.java,
    topic = ExperimentTopic.UiSystem,
)

val ScrollExperiment = Experiment(
    id = "ui_system_scroll_framework",
    name = "滚动组件",
    description = "用户交互",
    pageType = PageType.Activity,
    activity = ScrollDemoActivity::class.java,
    topic = ExperimentTopic.UiSystem,
)