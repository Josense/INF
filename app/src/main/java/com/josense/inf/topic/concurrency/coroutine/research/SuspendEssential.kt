package com.josense.inf.topic.concurrency.coroutine.research

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import faker.com.fasterxml.jackson.databind.util.ClassUtil.name
import kotlin.concurrent.thread
import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

fun linearCode() {
    fun requestName(): String {
        Thread.sleep(1000)
        return "Alice"
    }

    val name = requestName()
    println("Hello $name!")
}

fun callbackCode() {
    fun requestName(callback: (String) -> Unit) {
        thread {
            Thread.sleep(1000)
            callback("Alice")
        }

    }


    requestName {
        println("Hello $it!")
    }
}


enum class State {
    INIT, NAME_READY
}
fun suspendCode() {
    fun suspendRequestName(state: State): Any {
        when (state) {
            State.INIT -> {
                println("----start suspend----")
                return Unit
            }
            State.NAME_READY -> {
                println("---- end  suspend----")
                return "Alice"
            }

        }
    }
    suspendRequestName(State.INIT)
    Handler(Looper.getMainLooper()).postDelayed({
        val name = suspendRequestName(State.NAME_READY)
        println("Hello $name!")
    }, 1000)
}

class CoroutineScope {
    val handler = Handler(Looper.getMainLooper())


    fun sleep(timeMillis: Long) {

    }

    fun launch(action: () -> Unit) {

    }
}

fun suspendCodeV2() {
    class StateContinuation : Continuation<State> {
        private lateinit var state: State
        override val context: CoroutineContext = EmptyCoroutineContext
        override fun resumeWith(result: Result<State>) {
            val newState = result.getOrThrow()
            if (::state.isInitialized.not()) {
                if (newState == State.NAME_READY) error("不能直接从未初始的状态转换到 ready 状态")
                state = State.INIT
                suspendRequestName(state)
            } else if (state == State.INIT) {
                if (newState == State.INIT) error("不能恢复到相同的状态")
                state = State.NAME_READY
                suspendRequestName(State.NAME_READY)
            } else {
                error("挂起函数执行完毕，不能恢复到任何状态")
            }
        }

        fun suspendRequestName(state: State): Any {
            when (state) {
                State.INIT -> {
                    println("----start suspend----")
                    return Unit
                }
                State.NAME_READY -> {
                    println("---- end  suspend----")
                    return "Alice"
                }

            }
        }
    }
}

