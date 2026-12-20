package com.josense.inf.topic.thirdpartylibrary.preloader

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentHashMap

/** 单个请求的缓存新鲜度和网络等待策略。 */
data class PreloadPolicy(
    /** 缓存数据最多可使用的时长，单位为毫秒。 */
    val maxAgeMillis: Long,
    /** 缓存过期时是否先返回旧值，并在后台刷新。 */
    val allowStale: Boolean = false,
    /** loader 网络加载的超时时间，单位为毫秒。 */
    val timeoutMillis: Long = 5_000,
) {
    init {
        require(maxAgeMillis >= 0) { "maxAgeMillis must not be negative" }
        require(timeoutMillis > 0) { "timeoutMillis must be positive" }
    }
}

/**
 * 管理网络预加载：读取缓存、处理过期数据、合并相同请求并限制并发。
 * 传入的 CoroutineScope 决定任务生命周期；Android 页面通常传入 lifecycleScope 或 viewModelScope。
 */
class NetworkPreloader<T>(
    /** 缓存存储实现。 */
    private val cache: PreloadCache<T>,
    /** 预加载任务所属的协程作用域。 */
    private val scope: CoroutineScope,
    /** 允许同时执行的网络加载数量上限。 */
    maxConcurrentRequests: Int = 4,
    /** 当前时间来源，默认使用系统毫秒时间戳。 */
    private val clockMillis: () -> Long = System::currentTimeMillis,
) {
    /** 超出并发上限的加载任务会挂起等待许可。 */
    private val semaphore = Semaphore(maxConcurrentRequests.also {
        require(it > 0) { "maxConcurrentRequests must be positive" }
    })

    /** 正在运行的任务表；同一个 key 的调用共享同一个 Deferred。 */
    private val inFlight = ConcurrentHashMap<String, Deferred<T>>()

    /**
     * 启动后台预加载。缓存不存在或已过期时调用 loader；缓存仍新鲜时跳过网络请求。
     * 网络失败会交给 onError；协程取消会继续向上传递。
     */
    fun preload(
        key: String,
        policy: PreloadPolicy,
        onError: (Throwable) -> Unit = {},
        loader: suspend () -> T,
    ) = scope.launch {
        try {
            if (!isFresh(cache.get(key), policy)) {
                loadAndCache(key, policy, loader)
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            onError(error)
        }
    }

    /**
     * 获取数据：新鲜缓存直接返回；允许旧数据时先返回过期值并后台刷新；
     * 否则等待网络加载完成并返回新数据。
     */
    suspend fun get(
        key: String,
        policy: PreloadPolicy,
        loader: suspend () -> T,
    ): T {
        val cached = cache.get(key)
        if (isFresh(cached, policy)) return cached!!.value

        if (cached != null && policy.allowStale) {
            preload(key, policy, loader = loader)
            return cached.value
        }
        return loadAndCache(key, policy, loader)
    }

    /** 删除指定 key 的缓存，使下次读取重新加载网络数据。 */
    suspend fun invalidate(key: String) = cache.remove(key)

    /** 创建或复用同 key 的网络任务，成功后写缓存，并在完成时清理任务表。 */
    private suspend fun loadAndCache(
        key: String,
        policy: PreloadPolicy,
        loader: suspend () -> T,
    ): T {
        val candidate = scope.async(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            semaphore.withPermit {
                withTimeout(policy.timeoutMillis) { loader() }.also { value ->
                    cache.put(key, CacheEntry(value, clockMillis()))
                }
            }
        }
        val existing = inFlight.putIfAbsent(key, candidate)
        val shared = existing ?: candidate.also { task ->
            task.invokeOnCompletion { inFlight.remove(key, task) }
            task.start()
        }
        if (existing != null) candidate.cancel()
        return shared.await()
    }

    /** 根据写入时间和策略判断缓存是否仍新鲜。 */
    private fun isFresh(entry: CacheEntry<T>?, policy: PreloadPolicy): Boolean =
        entry != null && clockMillis() - entry.savedAtMillis <= policy.maxAgeMillis
}
