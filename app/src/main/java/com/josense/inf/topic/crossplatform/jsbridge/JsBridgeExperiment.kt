package com.josense.inf.topic.crossplatform.jsbridge

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.Keep
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val JsBridgeExperiment = Experiment(
    id = "cross_platform_js_bridge",
    name = "JSBridge",
    description = "WebView 中的 JavaScript 调用 Kotlin",
    topic = ExperimentTopic.CrossPlatform,
    page = { JsBridgePage() },
)

@Keep
private class AndroidBridge {
    // WebView 在后台线程调用此方法，返回值直接交给 JS。
    @JavascriptInterface
    fun add(a: Int, b: Int): Double = a.toDouble() + b
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun JsBridgePage() {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                // 注入的对象对所有 frame 可见，只允许加载随应用打包的页面。
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.blockNetworkLoads = true
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true
                }
                settings.javaScriptEnabled = true
                addJavascriptInterface(AndroidBridge(), "AndroidBridge")
                loadUrl("file:///android_asset/jsbridge.html")
            }
        },
        onRelease = { webView ->
            webView.removeJavascriptInterface("AndroidBridge")
            webView.destroy()
        },
    )
}
