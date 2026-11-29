package com.josense.inf.topic.thirdpartylibrary.retrofit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic


val RetrofitExperiment = Experiment(
    id = "third_party_retrofit",
    name = "Retrofit",
    description = "Retrofit 基本使用",
    topic = ExperimentTopic.ThirdPartyLibrary,
    page = ::RetrofitExperimentPage,
)


@Composable
fun RetrofitExperimentPage() {
    LaunchedEffect(true) {
//        retrofitBasicUsage()
//        okhttpBasicUsage()
        retrofitGsonUsage()
    }
}

