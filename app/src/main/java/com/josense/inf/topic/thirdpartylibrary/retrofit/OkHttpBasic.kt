package com.josense.inf.topic.thirdpartylibrary.retrofit

import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resumeWithException


suspend fun okhttpBasicUsage() {
    val response = suspendCancellableCoroutine<Response> { cont ->
        val url = "https://api.github.com/users/rengwuxian/repos"
        val client = OkHttpClient()
        val request: Request = Request.Builder().url(url).build()
        val call = client.newCall(request)
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                cont.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: Response) {
                cont.resumeWith(Result.success(response))
            }
        })

        cont.invokeOnCancellation {
            call.cancel()
        }
    }
    Log.d("RetrofitExperiment", "response:$response")
}