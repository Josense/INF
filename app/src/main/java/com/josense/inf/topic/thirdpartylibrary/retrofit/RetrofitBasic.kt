package com.josense.inf.topic.thirdpartylibrary.retrofit

import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import kotlin.coroutines.resumeWithException

interface GitHubService {
    @GET("users/{user}/repos")
    fun listRepos(@Path("user") user: String?): Call<List<Repo>>
}

data class Repo(
    val name: String
)

suspend fun retrofitBasicUsage() {
    val result = suspendCancellableCoroutine<List<Repo>> { cont ->
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.github.com")
//                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val service = retrofit.create<GitHubService>(GitHubService::class.java)
        val callback = service.listRepos("octocat")
        callback.enqueue(object : Callback<List<Repo>> {
            override fun onResponse(
                call: Call<List<Repo>?>,
                response: Response<List<Repo>?>
            ) {
                cont.resumeWith(Result.success(response.body()!!))
            }

            override fun onFailure(
                call: Call<List<Repo>?>,
                t: Throwable
            ) {
                cont.resumeWithException(t)
            }

        })

        cont.invokeOnCancellation {
            callback.cancel()
        }
    }
    Log.d("RetrofitExperiment", "result: $result")
}