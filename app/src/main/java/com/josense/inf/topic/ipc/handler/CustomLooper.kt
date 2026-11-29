package com.josense.inf.topic.ipc.handler

import java.util.concurrent.LinkedBlockingQueue

class CustomLooper {
    private var thread: Thread? = null
    private val messageQueue = LinkedBlockingQueue<Runnable>()
}