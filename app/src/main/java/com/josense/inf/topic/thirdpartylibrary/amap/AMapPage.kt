package com.josense.inf.topic.thirdpartylibrary.amap

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.amap.api.maps.AMap
import com.josense.inf.BuildConfig

private val mapTypes = listOf(
    "标准" to AMap.MAP_TYPE_NORMAL,
    "卫星" to AMap.MAP_TYPE_SATELLITE,
    "夜间" to AMap.MAP_TYPE_NIGHT,
)

@Composable
fun AMapPage() {
    if (!BuildConfig.HAS_AMAP_KEY) {
        Text(
            "请在 ~/.gradle/gradle.properties 中配置 AMAP_API_KEY 后重新构建。",
            modifier = Modifier.padding(24.dp),
        )
        return
    }

    var agreed by rememberSaveable { mutableStateOf(false) }
    if (!agreed) {
        val activity = LocalActivity.current
        MapPrivacyDialog(onAgree = { agreed = true }, onDecline = { activity?.finish() })
        return
    }

    var mapType by rememberSaveable { mutableIntStateOf(AMap.MAP_TYPE_NORMAL) }
    Column(Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            mapTypes.forEachIndexed { index, (label, type) ->
                SegmentedButton(
                    selected = mapType == type,
                    onClick = { mapType = type },
                    shape = SegmentedButtonDefaults.itemShape(index, mapTypes.size),
                    label = { Text(label) },
                )
            }
        }
        AMapComponent(mapType, Modifier.fillMaxSize())
    }
}

@Composable
private fun MapPrivacyDialog(onAgree: () -> Unit, onDecline: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDecline,
        title = { Text("使用高德地图") },
        text = {
            Text(buildAnnotatedString {
                append("为展示地图，高德地图 SDK 可能收集设备型号、系统版本、IP 地址和网络状态等信息。本实验不申请定位权限。\n\n")
                append("请阅读")
                withLink(LinkAnnotation.Url(
                    url = "https://lbs.amap.com/pages/privacy/",
                    styles = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline)),
                )) {
                    append("《高德开放平台隐私权政策》")
                }
                append("。同意后将加载地图，拒绝将返回实验列表。")
            })
        },
        confirmButton = { Button(onClick = onAgree) { Text("同意并加载") } },
        dismissButton = { TextButton(onClick = onDecline) { Text("不同意") } },
    )
}
