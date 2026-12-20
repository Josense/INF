package com.josense.inf.topic.thirdpartylibrary.preloader

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** 一条带写入时间的数据缓存，用于判断数据的新鲜度。 */
data class CacheEntry<T>(
    /** 被缓存的业务数据。 */
    val value: T,
    /** 写入缓存时的毫秒时间戳。 */
    val savedAtMillis: Long,
)

/** 预加载器依赖的缓存抽象，可替换成磁盘或其他缓存实现。 */
interface PreloadCache<T> {
    /** 按 key 读取缓存；不存在时返回 null。 */
    suspend fun get(key: String): CacheEntry<T>?

    /** 按 key 保存一条缓存。 */
    suspend fun put(key: String, entry: CacheEntry<T>)

    /** 删除指定 key 的缓存。 */
    suspend fun remove(key: String)
}

/**
 * 有容量上限的内存 LRU 缓存。
 * 最近访问的数据会保留；超过容量时移除最久未访问的数据。
 */
class MemoryPreloadCache<T>(private val maxEntries: Int = 100) : PreloadCache<T> {
    /** 保护缓存集合，避免多个协程并发读写。 */
    private val mutex = Mutex()

    /** accessOrder=true 表示每次访问都会更新条目顺序。 */
    private val entries = LinkedHashMap<String, CacheEntry<T>>(16, 0.75f, true)

    init {
        require(maxEntries > 0) { "maxEntries must be positive" }
    }

    /** 读取缓存；访问成功后会更新 LRU 顺序。 */
    override suspend fun get(key: String): CacheEntry<T>? = mutex.withLock {
        entries[key]
    }

    /** 写入缓存，并在条目超出容量时淘汰最久未访问的数据。 */
    override suspend fun put(key: String, entry: CacheEntry<T>) = mutex.withLock {
        entries[key] = entry
        while (entries.size > maxEntries) {
            entries.remove(entries.entries.first().key)
        }
    }

    /** 删除指定条目。 */
    override suspend fun remove(key: String) = mutex.withLock {
        entries.remove(key)
        Unit
    }
}
