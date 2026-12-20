package com.josense.inf.topic.thirdpartylibrary.preloader

import kotlinx.coroutines.CoroutineScope
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/** JSONPlaceholder 帖子的响应数据。 */
data class PreloadedPost(
    val id: Int,
    val title: String,
    val body: String,
)

/** Retrofit 网络接口；suspend 请求可直接作为预加载器的 loader。 */
interface PreloadPostApi {
    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): PreloadedPost
}

/** 使用 Retrofit 接口和指定协程作用域创建帖子预加载仓库。 */
fun createPostPreloadRepository(scope: CoroutineScope): PostPreloadRepository {
    val api = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PreloadPostApi::class.java)

    val preloader = NetworkPreloader(
        cache = MemoryPreloadCache<PreloadedPost>(maxEntries = 50),
        scope = scope,
        maxConcurrentRequests = 3,
    )
    return PostPreloadRepository(api, preloader)
}

/** 示例策略：缓存一分钟，过期时可先返回旧数据，单次请求最多等待 4 秒。 */
private val postPolicy = PreloadPolicy(
    maxAgeMillis = 60_000,
    allowStale = true,
    timeoutMillis = 4_000,
)

/** 封装帖子接口和预加载器，向业务提供预加载与读取方法。 */
class PostPreloadRepository(
    /** Retrofit 生成的帖子 API 实现。 */
    private val api: PreloadPostApi,
    /** 管理缓存和网络请求的预加载器。 */
    private val preloader: NetworkPreloader<PreloadedPost>,
) {
    /** 提前加载指定帖子；若缓存仍新鲜则不会重复请求网络。 */
    fun preload(id: Int) {
        preloader.preload("post:$id", postPolicy) { api.getPost(id) }
    }

    /** 获取指定帖子，具体使用缓存还是等待网络由预加载策略决定。 */
    suspend fun get(id: Int): PreloadedPost =
        preloader.get("post:$id", postPolicy) { api.getPost(id) }
}
