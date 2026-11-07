package com.josense.inf.topic.concurrency.coroutine.research

import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.kotlin.toObservable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.coroutines.suspendCoroutine
import kotlin.time.Duration.Companion.seconds

fun multiTaskByThread() {
    val workers = Dispatchers.Default.asExecutor()
    val timer = Executors.newSingleThreadScheduledExecutor()
    val completed = CountDownLatch(50_000)

    try {
        repeat(50_000) {
            workers.execute {
                timer.schedule(
                    {
                        workers.execute {
                            try {
                                print(".")
                            } finally {
                                completed.countDown()
                            }
                        }
                    },
                    5,
                    TimeUnit.SECONDS
                )
            }
        }

        // 相当于 coroutineScope 等待全部子任务完成
        completed.await()
    } finally {
        timer.shutdown()
    }
}

fun multiTaskByCoroutine() {
    runBlocking {
        withContext(Dispatchers.Default) {
            repeat(50_000) {
                this.launch {
                    delay(5.seconds)
                    print(".")
                }
            }
        }
    }
}

fun multiTaskByRx() {
    val workers = Schedulers.computation()
    (1..50_000)
        .toObservable()
        .flatMapCompletable {
            Completable
                .timer(5, TimeUnit.SECONDS, workers)
                .andThen(
                    Completable.fromAction {
                        print(".")
                    }
                )
                .subscribeOn(workers)
        }.blockingAwait()
}
