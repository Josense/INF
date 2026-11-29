package com.josense.inf.topic.ipc.handler

import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.Message
import android.util.Log
import android.widget.TableLayout
import androidx.core.util.Pools
import androidx.fragment.app.FragmentActivity
import androidx.viewpager.widget.ViewPager


class MainThreadHandlerExpActivity : FragmentActivity() {

    private  val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val handlerThread = HandlerThread("MyWorker")
        handlerThread.start()
        val workerHandler: Handler = object : Handler(handlerThread.getLooper()) {
            override fun handleMessage(msg: Message) {
                Log.d("Test", "当前执行线程: " + Thread.currentThread().getName()) // 输出: MyWorker
            }
        }


        workerHandler.post {

        }
    }


}