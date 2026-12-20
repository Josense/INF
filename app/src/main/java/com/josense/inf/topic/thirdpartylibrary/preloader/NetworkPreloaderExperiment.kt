package com.josense.inf.topic.thirdpartylibrary.preloader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** 在“三方库” topic 中注册网络预加载演示页面。 */
val NetworkPreloaderExperiment = Experiment(
    id = "third_party_network_preloader",
    name = "Network Preloader",
    description = "缓存、过期、去重与网络等待的预加载示例",
    topic = ExperimentTopic.ThirdPartyLibrary,
    page = ::NetworkPreloaderPage,
)

/** 页面内演示用的数据类型。 */
private data class DemoFeed(val title: String, val version: Int)

/** 通过按钮体验预加载、缓存命中和后台网络加载。 */
@Composable
fun NetworkPreloaderPage() {
    /** 页面退出时，rememberCoroutineScope 中的任务会随作用域取消。 */
    val scope = rememberCoroutineScope()
    /** 演示使用内存缓存，最多保留 20 条数据。 */
    val cache = remember { MemoryPreloadCache<DemoFeed>(maxEntries = 20) }
    /** 创建预加载管理器，并把并发网络请求限制为 2 个。 */
    val preloader = remember { NetworkPreloader(cache, scope, maxConcurrentRequests = 2) }
    /** 演示缓存 15 秒有效；过期后允许先显示旧数据并后台刷新。 */
    val policy = remember {
        PreloadPolicy(maxAgeMillis = 15_000, allowStale = true, timeoutMillis = 3_000)
    }
    var result by remember { mutableStateOf("尚未加载") }
    var requestCount by remember { mutableStateOf(0) }

    /** 模拟一次网络加载；真实接入时替换为 Retrofit suspend API。 */
    val loadFeed: suspend () -> DemoFeed = {
        delay(900) // 演示网络等待；实际项目替换成 Retrofit suspend API
        requestCount += 1
        DemoFeed("首页推荐内容", requestCount)
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("网络预加载", style = MaterialTheme.typography.headlineSmall)
        Text(
            "预加载任务由页面作用域管理；同一个 key 的请求会合并。缓存 15 秒内有效，" +
                "过期时先显示旧内容并在后台刷新。",
            style = MaterialTheme.typography.bodyMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                preloader.preload("home-feed", policy, loader = loadFeed)
                result = "已提交预加载（如果缓存新鲜则不会发请求）"
            }) {
                Text("预加载")
            }
            OutlinedButton(onClick = {
                scope.launch {
                    result = try {
                        val feed = preloader.get("home-feed", policy, loadFeed)
                        "${feed.title} · 网络版本 ${feed.version}"
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        "加载失败：${error.message ?: error::class.simpleName}"
                    }
                }
            }) {
                Text("读取数据")
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = result,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text("演示网络请求次数：$requestCount", style = MaterialTheme.typography.bodySmall)
        Text("实现位置：thirdpartylibrary/preloader/", style = MaterialTheme.typography.labelMedium)
    }
}
