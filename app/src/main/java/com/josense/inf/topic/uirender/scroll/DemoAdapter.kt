package com.josense.inf.topic.uirender.scroll

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DemoAdapter(
    private val items: List<String>
) : RecyclerView.Adapter<DemoAdapter.RowHolder>() {

    class RowHolder(val label: TextView) : RecyclerView.ViewHolder(label)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowHolder {
        val label = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false) as TextView
        return RowHolder(label)
    }

    override fun onBindViewHolder(holder: RowHolder, position: Int) {
        holder.label.text = items[position]
    }

    override fun getItemCount(): Int = items.size
}