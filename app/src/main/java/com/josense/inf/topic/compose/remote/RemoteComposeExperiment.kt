package com.josense.inf.topic.compose.remote

import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.topic.compose.remote.basicusage.RemoteComposeBasicUsage
import com.josense.inf.ui.components.ComposeLogoIcon

private val RemoteComposeBasicUsageExperiment = Experiment(
    id = "compose_remote_compose_basic_usage",
    name = "Remote Compose基本用法",
    description = "Remote Compose",
    icon = ComposeLogoIcon,
    page = ::RemoteComposeBasicUsage,
    topic = ExperimentTopic.Compose,
)

val RemoteComposeExperiments = listOf(
    RemoteComposeBasicUsageExperiment,
)