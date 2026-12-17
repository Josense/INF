package com.josense.inf.topic.crossplatform.jsi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.jsi.JsiDemo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val JsiExperiment = Experiment(
    id = "cross_platform_jsi",
    name = "JSI",
    description = "Hermes 中的 JavaScript 调用 C++",
    topic = ExperimentTopic.CrossPlatform,
    page = { JsiPage() },
)

@Composable
private fun JsiPage() {
    var first by rememberSaveable { mutableStateOf("20") }
    var second by rememberSaveable { mutableStateOf("22") }
    var result by rememberSaveable { mutableStateOf("") }
    var running by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val a = first.toIntOrNull()
    val b = second.toIntOrNull()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Hermes 中的 JavaScript 通过 JSI 调用 C++，返回值由 Compose 显示。")
        Text("nativeAdd(a, b)", fontFamily = FontFamily.Monospace)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IntegerField("参数 a", first, enabled = !running) {
                first = it
                result = ""
            }
            IntegerField("参数 b", second, enabled = !running) {
                second = it
                result = ""
            }
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !running && a != null && b != null,
            onClick = {
                if (a == null || b == null) return@Button
                running = true
                scope.launch {
                    try {
                        val sum = withContext(Dispatchers.Default) { JsiDemo.run(a, b) }
                        result = "$a + $b = ${sum.toLong()}"
                    } catch (error: IllegalStateException) {
                        result = "执行失败：${error.message}"
                    } finally {
                        running = false
                    }
                }
            },
        ) {
            Text(if (running) "运行中…" else "调用 C++")
        }
        if (a == null || b == null) {
            Text("请输入两个 32 位整数", color = MaterialTheme.colorScheme.error)
        } else {
            Text(result, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun RowScope.IntegerField(
    label: String,
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.weight(1f),
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
