package com.josense.inf.topic.concurrency.coroutine.research

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class StacktraceRecovery {

    suspend fun awaitMockRequest() {
        coroutineScope {
            launch(Dispatchers.IO) {
                request()
            }
        }
    }


    private fun request(): String {
        return throwError()
    }

    private fun throwError(): String {
//        error("Invalid request!")
        return ""
    }
}