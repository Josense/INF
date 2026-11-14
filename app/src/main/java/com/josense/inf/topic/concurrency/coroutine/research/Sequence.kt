package com.josense.inf.topic.concurrency.coroutine.research

import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.createCoroutine
import kotlin.coroutines.resume

fun createCounter(): () -> Int {
    var count = 0
    return { count++ }
}

fun main() {
    val next = createCounter()

    println(next()) // 0
    println(next()) // 1
    println(next()) // 2
    println(next()) // 3

    val continuation = Int::increment.createCoroutine(0, IncrementContinuation())
    continuation.resume(Unit)
}


suspend fun Int.increment(): Int = this + 1

class IncrementContinuation: Continuation<Int> {
    var count: Int = 0
        private set

    override val context: CoroutineContext = EmptyCoroutineContext

    override fun resumeWith(result: Result<Int>) {
        result.onSuccess {
            count = it
        }.onFailure {
            throw it
        }
    }
}