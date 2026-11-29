package com.josense.inf.topic.thirdpartylibrary.retrofit

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import kotlin.coroutines.resumeWithException

interface JsonPlaceHolderService {
    @GET("posts")
    fun listRepos(): Call<List<Post>>
}

data class Post(
//    val name: String
    val userId: String,
    val id: String,
    val title: String,
    val body: String,
)

suspend fun retrofitGsonUsage() {
    withContext(
        context = Dispatchers.Default
    ) {
        val adapter = Gson().getAdapter(TypeToken.get(Post::class.java))
        Log.d("RetrofitExperiment", "adapter:$adapter")
    }
    val result = suspendCancellableCoroutine { cont ->
        val retrofit = Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com")
//            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val service = retrofit.create<JsonPlaceHolderService>(JsonPlaceHolderService::class.java)
        val callback = service.listRepos()
        callback.enqueue(object : Callback<List<Post>> {
            override fun onResponse(
                call: Call<List<Post>>,
                response: Response<List<Post>>
            ) {
                cont.resumeWith(Result.success(response.body()!!))
            }

            override fun onFailure(
                call: Call<List<Post>>,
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