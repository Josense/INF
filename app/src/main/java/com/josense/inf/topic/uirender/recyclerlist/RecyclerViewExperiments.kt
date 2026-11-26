package com.josense.inf.topic.uirender.recyclerlist

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.topic.uirender.blur.BlurDemo
import kotlin.random.Random

val RecyclerViewExperiment = Experiment(
    id = "ui_system_recycler_view_experiment",
    name = "RecyclerView原理实验",
    description = "长列表",
    page = ::RecyclerViewDemo,
    topic = ExperimentTopic.UiSystem,
)

@Composable
fun RecyclerViewDemo() {
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { context ->
            val layoutManger = GridLayoutManager(context, 3, GridLayoutManager.VERTICAL, false)
            layoutManger.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return if (position % 3 == 0) 2 else 1
                }
            }
            val listAdapter = ListAdapter((1..100).toList())
            RecyclerView(context).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT)
                layoutManager = layoutManger
                adapter = listAdapter
            }
        })
    }
}

class ListAdapter(private val list: List<Int>): RecyclerView.Adapter<ListAdapter.DemoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DemoViewHolder {
        val view = TextView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 200)
        }
        return DemoViewHolder(view)
    }

    override fun onBindViewHolder(holder: DemoViewHolder, position: Int) {
        (holder.itemView as? TextView)?.apply {
            text = list[position].toString()
            setBackgroundColor(Random.nextInt())
        }
    }

    override fun getItemCount(): Int = list.size

    class DemoViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {

    }
}
