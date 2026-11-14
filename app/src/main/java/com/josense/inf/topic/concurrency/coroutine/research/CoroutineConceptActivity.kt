package com.josense.inf.topic.concurrency.coroutine.research

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.josense.inf.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asContextElement
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

class CoroutineConceptActivity: ComponentActivity() {
    private val threadLocal = ThreadLocal<String?>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val view = LayoutInflater.from(this).inflate(R.layout.layout_activity_coroutine_concept, window.decorView as ViewGroup, false)
        setContentView(view)
        view.setOnClickListener {
            println("clicked!")
        }
    }

    fun threadLocalDemo() {
        lifecycleScope.launch(Dispatchers.Main) {

            threadLocal.set("main")
            Log.d("CoroutineDebug", "Pre-main, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            val job = lifecycleScope.launch(Dispatchers.IO + threadLocal.asContextElement(value = "launch")) {
                Log.d("CoroutineDebug", "Launch start, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
                yield()
                Log.d("CoroutineDebug", "After yield, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
            }
            job.join()
            Log.d("CoroutineDebug", "Post-main, current thread: ${Thread.currentThread()}, thread local value: '${threadLocal.get()}'")
        }
    }

    fun stacktraceRecoveryDemo() {
        lifecycleScope.launch {
            StacktraceRecovery().awaitMockRequest()
        }
    }

}