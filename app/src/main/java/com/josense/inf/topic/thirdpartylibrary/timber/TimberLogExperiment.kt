package com.josense.inf.topic.thirdpartylibrary.timber

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val TimberLogExperiment = Experiment(
    id = "third_party_timber_log",
    name = "Timber-Log",
    description = "Timber日志库",
    topic = ExperimentTopic.ThirdPartyLibrary,
    page = ::TimberLogPage
)

@Composable
fun TimberLogPage() {
    LaunchedEffect(true) {
        try {
            throw AssertionError()
        } catch (e: Throwable) {
            Forest.plant(DebugTree())
            Forest.logV(e.stackTraceToString())
        }
    }
}
