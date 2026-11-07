package com.josense.inf.topic.concurrency.coroutine.research

import android.view.View
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

suspend fun View.awaitClick(): Unit  {
    withContext(Dispatchers.Main.immediate) {
        try {
            suspendCancellableCoroutine<Unit> { continuation ->
                setOnClickListener {
                    // 先移除，防止后续点击重复恢复。
                    setOnClickListener(null)

                    if (continuation.isActive) {
                        continuation.resume(Unit)
                    }
                }
            }
        } finally {
            // 正常完成或取消后，都在主线程执行清理。
            setOnClickListener(null)
        }
    }
}