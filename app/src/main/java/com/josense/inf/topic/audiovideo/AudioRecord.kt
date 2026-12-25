package com.josense.inf.topic.audiovideo

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal suspend fun recordPcm(context: Context, file: File, stop: CompletableDeferred<Unit>) {
    check(context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    val channel = AudioFormat.CHANNEL_IN_MONO
    val encoding = AudioFormat.ENCODING_PCM_16BIT
    val minimum = AudioRecord.getMinBufferSize(SAMPLE_RATE, channel, encoding)
    check(minimum > 0) { "设备不支持当前录音格式" }
    val buffer = ByteArray(SAMPLE_RATE / 50 * 2) // 每次读取 20 ms 的 PCM
    val recorder = AudioRecord(
        MediaRecorder.AudioSource.MIC, SAMPLE_RATE, channel, encoding, maxOf(minimum, buffer.size * 2)
    )
    try {
        check(recorder.state == AudioRecord.STATE_INITIALIZED) { "麦克风初始化失败" }
        recorder.startRecording()
        check(recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) { "麦克风不可用" }
        writeWav(file) { output ->
            while (!stop.isCompleted) {
                currentCoroutineContext().ensureActive()
                val count = recorder.read(buffer, 0, buffer.size)
                check(count > 0) { "读取 PCM 失败 ($count)" }
                output.write(buffer, 0, count)
            }
        }
        recorder.stop()
    } finally {
        recorder.release()
    }
}
