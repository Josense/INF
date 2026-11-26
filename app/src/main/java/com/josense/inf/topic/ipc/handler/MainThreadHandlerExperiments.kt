package com.josense.inf.topic.ipc.handler

import com.josense.inf.data.PageType
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val IPCMainThreadHandlerExperiment = Experiment(
    id = "ipc_main_thread_handler_experiment",
    name = "主线程 Handler 实验",
    description = "多线程通信",
    pageType = PageType.Activity,
    topic = ExperimentTopic.IPC,
)