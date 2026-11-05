package com.josense.inf.topic.uirender.scroll

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.josense.inf.R


class ScrollDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setNestedScrollParentChildDemo()
    }

    private fun setScrollViewDemo() {
        setContentView(R.layout.layout_activity_scroll_demo)
    }

    private fun setNestedScrollParentDemo() {
        setContentView(R.layout.layout_activity_scroll_demo_nested_parent)

        val list = findViewById<RecyclerView>(R.id.list)
        val items = (1..100).map { "列表项 $it" }

        list.layoutManager = LinearLayoutManager(this)
        list.adapter = DemoAdapter(items)
    }

    private fun setNestedScrollParentChildDemo() {
        setContentView(R.layout.layout_activity_scroll_demo_nested_parent_child)
    }
}