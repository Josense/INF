package com.josense.inf.data.experiment

import android.os.Build
import com.josense.inf.topic.audiovideo.AudioVideoExperiments
import com.josense.inf.topic.compose.a2ui.A2UIExperimentsExperiments
import com.josense.inf.topic.compose.basiclayout.ComposeBasicLayoutExperiments
import com.josense.inf.topic.compose.layout.LayoutInternalsExperiments
import com.josense.inf.topic.compose.modifier.ComposeModifierExperiments
import com.josense.inf.topic.compose.remote.RemoteComposeExperiments
import com.josense.inf.topic.compose.state.ComposeStateManageExperiments
import com.josense.inf.topic.compose.touchevent.TouchEventExperiments
import com.josense.inf.topic.concurrency.ConcurrencyExperiments
import com.josense.inf.topic.crossplatform.jsbridge.JsBridgeExperiment
import com.josense.inf.topic.crossplatform.jsi.JsiExperiment
import com.josense.inf.topic.crossplatform.rn.ReactNativeExperiment
import com.josense.inf.topic.ipc.broadcast.ImplicitBroadcastsExperiment
import com.josense.inf.topic.thirdpartylibrary.amap.AMapExperiment
import com.josense.inf.topic.thirdpartylibrary.enrichedmarkdown.EnrichedMarkdownExperiment
import com.josense.inf.topic.thirdpartylibrary.retrofit.RetrofitExperiment
import com.josense.inf.topic.thirdpartylibrary.preloader.NetworkPreloaderExperiment
import com.josense.inf.topic.thirdpartylibrary.timber.TimberLogExperiment
import com.josense.inf.topic.uirender.blur.BlurExperiment
import com.josense.inf.topic.uirender.custom_compose.CustomComposeExperiment
import com.josense.inf.topic.uirender.custom_view.CustomViewExperiment
import com.josense.inf.topic.uirender.recyclerlist.RecyclerViewExperiment
import com.josense.inf.topic.uirender.recyclerlist.recipes.RecipeListExperiment
import com.josense.inf.topic.uirender.recyclerlist.pager.MultiTabListExperiment
import com.josense.inf.topic.uirender.scroll.ScrollExperiment
import com.josense.inf.topic.uirender.scroll.TouchExperiment
import com.josense.inf.topic.uirender.view_system_internals.ViewSystemInternalsExperiment
import com.josense.inf.topic.viewmodel.internals.ViewModelInternalsExperiment
import com.josense.inf.topic.viewmodel.lifecycles.ViewModelLifecycleExperiment
import com.josense.inf.topic.viewmodel.savedstatehandle.ViewModelSavedStateHandleExperiment
import kotlin.to


val ExperimentsData: Map<String, Map<String, Experiment>> = mapOf(
    ExperimentTopic.Compose.topicName to mutableMapOf<String, Experiment>().apply {
        buildList {
            // 基本布局
            addAll(ComposeBasicLayoutExperiments)
            // 状态管理
            addAll(ComposeStateManageExperiments)
            // Modifier
            addAll(ComposeModifierExperiments)
            // 布局原理
            addAll(LayoutInternalsExperiments)
            // 触控交互
            addAll(TouchEventExperiments)
            // A2UI
            addAll(A2UIExperimentsExperiments)
            // remote compose
            addAll(RemoteComposeExperiments)
        }.reversed().forEach { this[it.id] = it }
    },
    ExperimentTopic.Concurrency.topicName to mutableMapOf<String, Experiment>().apply {
        ConcurrencyExperiments.reversed().forEach { this[it.id] = it }
    },
    ExperimentTopic.ViewModel.topicName to mapOf(
        ViewModelLifecycleExperiment.id to ViewModelLifecycleExperiment,
        ViewModelSavedStateHandleExperiment.id to ViewModelSavedStateHandleExperiment,
        ViewModelInternalsExperiment.id to ViewModelInternalsExperiment,
    ),
    ExperimentTopic.UiSystem.topicName to mapOf(
        CustomViewExperiment.id to CustomViewExperiment,
        CustomComposeExperiment.id to CustomComposeExperiment,
        BlurExperiment.id to BlurExperiment,
        TouchExperiment.id to TouchExperiment,
        ScrollExperiment.id to ScrollExperiment,
        RecyclerViewExperiment.id to RecyclerViewExperiment,
        RecipeListExperiment.id to RecipeListExperiment,
        MultiTabListExperiment.id to MultiTabListExperiment,
        ViewSystemInternalsExperiment.id to ViewSystemInternalsExperiment,
    ),
    ExperimentTopic.IPC.topicName to mapOf(
        ImplicitBroadcastsExperiment.id to ImplicitBroadcastsExperiment,
    ),
    ExperimentTopic.CrossPlatform.topicName to mapOf(
        ReactNativeExperiment.id to ReactNativeExperiment,
        JsBridgeExperiment.id to JsBridgeExperiment,
        JsiExperiment.id to JsiExperiment,
    ),
    ExperimentTopic.ThirdPartyLibrary.topicName to mapOf(
        EnrichedMarkdownExperiment.id to EnrichedMarkdownExperiment,
        RetrofitExperiment.id to RetrofitExperiment,
        NetworkPreloaderExperiment.id to NetworkPreloaderExperiment,
        TimberLogExperiment.id to TimberLogExperiment,
        AMapExperiment.id to AMapExperiment,
    ),
    ExperimentTopic.AudioVideo.topicName to AudioVideoExperiments.associateBy { it.id },
)




