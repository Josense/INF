package com.josense.inf.topic.concurrency.coroutine.research

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.josense.inf.R

class CoroutineConceptActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.layout_activity_coroutine_concept)
    }
}