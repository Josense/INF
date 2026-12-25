package com.josense.inf.topic.audiovideo

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

internal const val SAMPLE_RATE = 44_100
internal const val WAV_HEADER_SIZE = 44
internal const val AAC_FILE = "media-recorder.m4a"
internal const val PCM_FILE = "audio-record.wav"

// 先写临时文件，录音过短、权限被收回或写入失败时保留上次成功的录音。
internal suspend fun saveRecording(target: File, record: suspend (File) -> Unit) {
    val temp = File.createTempFile("recording-", ".tmp", target.parentFile)
    try {
        record(temp)
        check(temp.length() > 0 && temp.renameTo(target)) { "录音未保存" }
    } finally {
        temp.delete()
    }
}

// 实验内统一使用单声道、16 位小端 PCM。录完后再回填两个长度字段。
internal inline fun writeWav(file: File, writePcm: (RandomAccessFile) -> Unit) {
    RandomAccessFile(file, "rw").use { output ->
        output.setLength(0)
        output.seek(WAV_HEADER_SIZE.toLong())
        writePcm(output)
        val size = output.length() - WAV_HEADER_SIZE
        check(size in 2..(0xffffffffL - 36) && size % 2 == 0L) { "PCM 数据长度无效" }
        val header = ByteBuffer.allocate(WAV_HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN)
            .put("RIFF".toByteArray()).putInt((size + 36).toInt())
            .put("WAVEfmt ".toByteArray()).putInt(16)
            .putShort(1).putShort(1).putInt(SAMPLE_RATE)
            .putInt(SAMPLE_RATE * 2).putShort(2).putShort(16)
            .put("data".toByteArray()).putInt(size.toInt())
        output.seek(0)
        output.write(header.array())
    }
}

internal fun writeTestTone(file: File) = writeWav(file) { output ->
    // 440 Hz 正弦测试信号，首尾淡入淡出以避免爆音。
    val frames = SAMPLE_RATE * 3
    val pcm = ByteBuffer.allocate(frames * 2).order(ByteOrder.LITTLE_ENDIAN)
    repeat(frames) { i ->
        val gain = minOf(i, frames - 1 - i, 441) / 441.0
        pcm.putShort((4_000 * gain * sin(2 * PI * 440 * i / SAMPLE_RATE)).toInt().toShort())
    }
    output.write(pcm.array())
}
