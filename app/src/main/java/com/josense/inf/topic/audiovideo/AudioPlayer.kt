package com.josense.inf.topic.audiovideo

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal object AudioPlayer {
    suspend fun play(file: File, progress: (Int, Int) -> Unit) = withContext(Dispatchers.IO) {
        val channel = AudioFormat.CHANNEL_OUT_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minimum = AudioTrack.getMinBufferSize(SAMPLE_RATE, channel, encoding)
        check(minimum > 0) { "设备不支持当前播放格式" }
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
            .setAudioFormat(
                AudioFormat.Builder().setSampleRate(SAMPLE_RATE)
                    .setChannelMask(channel).setEncoding(encoding).build()
            )
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(minimum * 2)
            .build()
        try {
            // 仅接收 writeWav 生成的固定格式，文件头不能作为采样送入 AudioTrack。
            val frames = (file.length() - WAV_HEADER_SIZE) / 2
            check(frames > 0) { "没有可播放的采样" }
            val duration = (frames * 1000 / SAMPLE_RATE).toInt()
            val buffer = ByteArray(minimum)
            track.play()
            file.inputStream().use { input ->
                input.channel.position(WAV_HEADER_SIZE.toLong())
                while (true) {
                    val size = input.read(buffer)
                    if (size < 0) break
                    var offset = 0
                    while (offset < size) {
                        currentCoroutineContext().ensureActive()
                        val count = track.write(buffer, offset, size - offset)
                        check(count > 0) { "写入 PCM 失败 ($count)" }
                        offset += count
                    }
                    progress((track.playbackHeadPosition * 1000L / SAMPLE_RATE).toInt(), duration)
                }
            }
            // 极短的录音可能达不到流式播放的启动阈值，用静音补足一个缓冲区。
            if (frames < track.bufferSizeInFrames) {
                val padding = ByteArray((track.bufferSizeInFrames - frames).toInt() * 2)
                track.write(padding, 0, padding.size)
            }
            // write 返回只表示数据已入队，等播放头走完再释放尾部采样。
            val drained = withTimeoutOrNull(2_000L + track.bufferSizeInFrames * 1000L / SAMPLE_RATE) {
                while (track.playbackHeadPosition < frames) delay(20)
            }
            checkNotNull(drained) { "等待播放结束超时" }
            Unit
        } finally {
            track.release()
        }
    }
}
