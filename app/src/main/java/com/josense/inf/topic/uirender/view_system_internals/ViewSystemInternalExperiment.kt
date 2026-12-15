package com.josense.inf.topic.uirender.view_system_internals

import com.josense.inf.data.PageType
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.topic.uirender.scroll.GestureDemoActivity

val ViewSystemInternalsExperiment = Experiment(
    id = "ui_system_view_system_internals",
    name = "View的绘制流程",
    description = "View 体系",
    pageType = PageType.Activity,
    activity = ViewSystemInternalsActivity::class.java,
    topic = ExperimentTopic.UiSystem,
)