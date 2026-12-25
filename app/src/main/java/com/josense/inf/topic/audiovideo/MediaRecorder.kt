package com.josense.inf.topic.audiovideo

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import kotlinx.coroutines.CompletableDeferred

@Suppress("DEPRECATION")
internal suspend fun recordAac(context: Context, file: File, stop: CompletableDeferred<Unit>) {
    val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
    } else {
        MediaRecorder()
    }
    try {
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        recorder.setAudioChannels(1)
        recorder.setAudioSamplingRate(SAMPLE_RATE)
        recorder.setAudioEncodingBitRate(96_000)
        recorder.setOutputFile(file)
        recorder.setOnErrorListener { _, what, extra ->
            stop.completeExceptionally(IllegalStateException("编码失败 ($what, $extra)"))
        }
        recorder.prepare()
        check(!stop.isCompleted) { "录音时间过短" }
        recorder.start()
        stop.await()
        // 没有收到有效采样时 stop 会抛出异常，此时不能发布临时文件。
        recorder.stop()
    } finally {
        recorder.release()
    }
}
