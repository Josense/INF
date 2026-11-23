package com.josense.inf.topic.compose.a2ui

import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.topic.compose.a2ui.basicusage.A2UIBasicUsage
import com.josense.inf.ui.components.ComposeLogoIcon


private val ComposeA2UIExperiment = Experiment(
    id = "compose_a2ui_basic_usage",
    name = "A2UI基本用法",
    description = "A2UI",
    icon = ComposeLogoIcon,
    page = ::A2UIBasicUsage,
    topic = ExperimentTopic.Compose,
)

val A2UIExperimentsExperiments = listOf(
    ComposeA2UIExperiment,
)