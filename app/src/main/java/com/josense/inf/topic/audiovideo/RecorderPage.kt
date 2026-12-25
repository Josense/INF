package com.josense.inf.topic.audiovideo

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Mic
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleStartEffect
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun RecorderPage(
    fileName: String,
    format: String,
    player: String,
    record: suspend (Context, File, CompletableDeferred<Unit>) -> Unit,
) {
    val context = LocalContext.current
    val target = remember { File(context.noBackupFilesDir, fileName) }
    val scope = rememberCoroutineScope()
    var stop by remember { mutableStateOf<CompletableDeferred<Unit>?>(null) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var status by remember { mutableStateOf(if (target.exists()) "已有录音" else "准备录音") }
    var denied by remember { mutableStateOf(false) }

    fun startRecording() {
        if (stop != null) return
        val signal = CompletableDeferred<Unit>()
        stop = signal
        denied = false
        elapsed = 0
        status = "正在录音"
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    saveRecording(target) { record(context, it, signal) }
                }
                status = "录音已保存"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = "录音失败，请检查麦克风或延长录音时间"
            } finally {
                stop = null
            }
        }
    }

    val permission = Manifest.permission.RECORD_AUDIO
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording() else {
            denied = true
            status = "需要麦克风权限才能录音"
        }
    }
    LifecycleStartEffect(Unit) {
        onStopOrDispose { stop?.complete(Unit) }
    }
    LaunchedEffect(stop) {
        val started = SystemClock.elapsedRealtime()
        while (stop != null) {
            elapsed = SystemClock.elapsedRealtime() - started
            delay(100)
        }
    }

    AudioPanel(
        status = status,
        time = audioTime(elapsed),
        active = stop != null,
        icon = Icons.TwoTone.Mic,
        action = if (stop == null) "开始录音" else "停止并保存",
        onClick = {
            when {
                stop != null -> stop?.complete(Unit)
                context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED -> startRecording()
                else -> request.launch(permission)
            }
        },
    ) {
        Text("44.1 kHz · 单声道 · $format")
        Text("保存后可在 $player 中回放。")
        Text("录音保存在应用内的 $fileName，每次成功保存会替换上一次录音。")
        if (denied) {
            TextButton(onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
                )
            }) { Text("前往应用设置") }
        }
    }
}
