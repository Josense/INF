package com.josense.inf.topic.ipc.handler

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.FragmentActivity
import kotlin.concurrent.thread

class MainThreadHandlerExpActivity : FragmentActivity() {

    private  val handler = Handler(Looper.getMainLooper())
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        thread {

        }
    }


}