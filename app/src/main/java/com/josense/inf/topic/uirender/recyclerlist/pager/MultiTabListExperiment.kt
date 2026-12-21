package com.josense.inf.topic.uirender.recyclerlist.pager

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.ViewList
import com.josense.inf.data.PageType
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val MultiTabListExperiment = Experiment(
    id = "ui_system_viewpager_multi_tab_lists",
    name = "ViewPager + Fragment",
    description = "ViewPager",
    topic = ExperimentTopic.UiSystem,
    icon = Icons.AutoMirrored.TwoTone.ViewList,
    pageType = PageType.Activity,
    activity = MultiTabListActivity::class.java,
)
