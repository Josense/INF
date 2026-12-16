package com.josense.inf.topic.thirdpartylibrary.amap

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Map
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val AMapExperiment = Experiment(
    id = "third_party_amap",
    name = "高德地图",
    description = "拖动、缩放地图，切换标准、卫星和夜间模式",
    topic = ExperimentTopic.ThirdPartyLibrary,
    icon = Icons.TwoTone.Map,
    page = ::AMapPage,
)
