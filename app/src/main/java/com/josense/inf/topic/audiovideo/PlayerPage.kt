package com.josense.inf.topic.audiovideo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.PlayArrow
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class Source(val title: String, val recording: File? = null)

@Composable
internal fun PlayerPage(
    supportsAac: Boolean,
    play: suspend (File, (Int, Int) -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sources = remember {
        buildList {
            if (supportsAac) add(Source("MediaRecorder 录音 · M4A", File(context.noBackupFilesDir, AAC_FILE)))
            add(Source("AudioRecord 录音 · WAV", File(context.noBackupFilesDir, PCM_FILE)))
            add(Source("测试音 · 440 Hz · 3 秒"))
        }
    }
    var selected by remember { mutableStateOf(sources.first { it.recording?.exists() != false }) }
    var playback by remember { mutableStateOf<Job?>(null) }
    var position by remember { mutableStateOf(0 to 0) }
    var status by remember { mutableStateOf("准备播放") }

    fun startPlayback() {
        position = 0 to 0
        status = "正在播放"
        playback = scope.launch {
            try {
                val file = selected.recording ?: withContext(Dispatchers.IO) {
                    File(context.cacheDir, "audio-test.wav").also(::writeTestTone)
                }
                play(file) { elapsed, duration -> position = elapsed to duration }
                position = position.second to position.second
                status = "播放完成"
            } catch (e: CancellationException) {
                status = "已停止"
                throw e
            } catch (e: Exception) {
                status = "播放失败，请更换音源或重新录音"
            } finally {
                playback = null
            }
        }
    }

    LifecycleStartEffect(Unit) {
        onStopOrDispose { playback?.cancel() }
    }
    val (elapsed, duration) = position
    AudioPanel(
        status = status,
        time = audioTime(elapsed.toLong()),
        active = playback != null,
        icon = Icons.TwoTone.PlayArrow,
        action = if (playback == null) "开始播放" else "停止播放",
        onClick = { playback?.cancel() ?: startPlayback() },
    ) {
        LinearProgressIndicator(
            progress = { if (duration > 0) elapsed.toFloat() / duration else 0f },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("选择音源", style = MaterialTheme.typography.titleMedium)
        Column(Modifier.selectableGroup()) {
            sources.forEach { source ->
                val available = remember(source) { source.recording?.exists() != false }
                val enabled = available && playback == null
                Row(
                    Modifier.fillMaxWidth().selectable(
                        selected = selected == source,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = {
                            selected = source
                            position = 0 to 0
                            status = "准备播放"
                        }
                    ).padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected == source, onClick = null, enabled = enabled)
                    Text(
                        source.title + if (available) "" else "（暂无录音）",
                        modifier = Modifier.padding(start = 12.dp),
                        color = if (available) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (!supportsAac) Text("AudioTrack 读取 WAV 中的 16 位 PCM 采样，按 44.1 kHz 单声道播放。")
    }
}
