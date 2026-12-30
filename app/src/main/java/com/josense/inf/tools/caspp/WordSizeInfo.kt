package com.josense.inf.tools.caspp

import android.os.Build
import android.os.Process
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.nio.ByteOrder


@Preview(showBackground = true)
@Composable
fun WordSizeInfo() {
    Column {
        Column(
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp)
        ) {
            // 字长（虚拟地址空间大小相关，64位 / 32位）
            Text("支持的 ABI 架构列表")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(Build.SUPPORTED_ABIS) { abi ->
                    AssistChip(onClick = {}, label = {
                        Text(abi)
                    })
                }
            }
        }
        HorizontalDivider()
        // 当前进程中运行的 ART 虚拟机（Runtime）的位数
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("当前进程 ART 虚拟机位数  ")
            Text(
                (if (Process.is64Bit()) 64 else 32).toString(),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        HorizontalDivider()
        // 小端法 or 大端法
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("字节顺序")
            Text(
                if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) "小端法" else "大端法",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}