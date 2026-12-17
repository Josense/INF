package com.josense.inf.topic.uirender.recyclerlist.recipes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.RestaurantMenu
import com.josense.inf.data.PageType
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val RecipeListExperiment = Experiment(
    id = "ui_system_recycler_view_recipes",
    name = "RecyclerView 食谱列表",
    description = "Activity + XML · DummyJSON 图文食谱",
    topic = ExperimentTopic.UiSystem,
    icon = Icons.TwoTone.RestaurantMenu,
    pageType = PageType.Activity,
    activity = RecipeListActivity::class.java,
)
