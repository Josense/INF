package com.josense.inf.topic.uirender.view_system_internals

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Choreographer
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.facebook.react.internal.ChoreographerProvider
import com.josense.inf.R
import timber.log.Timber
import kotlin.concurrent.thread

class ViewSystemInternalsActivity : ComponentActivity() {

    companion object {
        private const val TAG = "ViewSystemInternalsActivity"
    }

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        setContentView(R.layout.layout_activity_view_system_internals)

        val textView = findViewById<TextView>(R.id.textView)
        thread {
            try {
                textView.text = "onCreate!"
                Log.d(TAG, "update TextView on sub thread success!")
            } catch (e: Exception) {
                Log.e(TAG, e.stackTraceToString())
            }
            textView.postInvalidate()

        }
    }
}