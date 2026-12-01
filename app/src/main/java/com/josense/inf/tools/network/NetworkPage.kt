package com.josense.inf.tools.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.net.Inet4Address
import java.net.Inet6Address

@Composable
fun NetworkPage() {
    val context = LocalContext.current
    val manager = remember(context) {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }
    var info by remember(manager) { mutableStateOf(readNetworkInfo(manager)) }

    DisposableEffect(manager) {
        var currentNetwork = manager.activeNetwork
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                currentNetwork = network
                info = NetworkInfo(connected = true)
            }

            override fun onLinkPropertiesChanged(network: Network, properties: LinkProperties) {
                if (network == currentNetwork) {
                    info = info.copy(
                        interfaceName = properties.interfaceName,
                        ipv4 = properties.ipAddresses(ipv6 = false),
                        ipv6 = properties.ipAddresses(ipv6 = true)
                    )
                }
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                if (network == currentNetwork) {
                    info = info.copy(type = capabilities.networkType())
                }
            }

            override fun onLost(network: Network) {
                if (network == currentNetwork) {
                    currentNetwork = null
                    info = NetworkInfo()
                }
            }
        }
        // Deliver callbacks on the main thread, using the supplied properties instead of
        // querying synchronously in onAvailable (where they may not be ready yet).
        manager.registerDefaultNetworkCallback(callback, Handler(Looper.getMainLooper()))
        onDispose { manager.unregisterNetworkCallback(callback) }
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        NetworkInfoCard("当前默认网络", if (info.connected) info.type else "未连接网络")
        if (info.connected) {
            NetworkInfoCard("网卡名称", info.interfaceName ?: "暂不可用")
        }
        NetworkInfoCard("IPv4 地址", info.ipv4.ifEmpty { listOf("暂无 IPv4 地址") }.joinToString("\n"))
        NetworkInfoCard("IPv6 地址", info.ipv6.ifEmpty { listOf("暂无 IPv6 地址") }.joinToString("\n"))
        OutlinedButton(onClick = { info = readNetworkInfo(manager) }) {
            Text("刷新")
        }
        Text(
            text = "显示应用当前默认网络的本机地址，可长按选择复制。网络变化时自动更新。\n" +
                "本机地址不一定是公网出口 IP；启用 VPN 时可能显示 VPN 地址。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NetworkInfoCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            SelectionContainer {
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private data class NetworkInfo(
    val connected: Boolean = false,
    val type: String = "正在获取网络信息",
    val interfaceName: String? = null,
    val ipv4: List<String> = emptyList(),
    val ipv6: List<String> = emptyList()
)

private fun readNetworkInfo(manager: ConnectivityManager): NetworkInfo {
    val network = manager.activeNetwork ?: return NetworkInfo()
    val properties = manager.getLinkProperties(network)
    return NetworkInfo(
        connected = true,
        type = manager.getNetworkCapabilities(network)?.networkType() ?: "暂不可用",
        interfaceName = properties?.interfaceName,
        ipv4 = properties?.ipAddresses(ipv6 = false).orEmpty(),
        ipv6 = properties?.ipAddresses(ipv6 = true).orEmpty()
    )
}

private fun LinkProperties.ipAddresses(ipv6: Boolean): List<String> = linkAddresses
    .map { it.address }
    .filter { address ->
        !address.isLoopbackAddress &&
            if (ipv6) address is Inet6Address else address is Inet4Address
    }
    .mapNotNull { it.hostAddress }
    .distinct()

private fun NetworkCapabilities.networkType(): String = when {
    hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
    hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
    hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "移动网络"
    hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "以太网"
    hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "蓝牙网络"
    else -> "其他网络"
}
