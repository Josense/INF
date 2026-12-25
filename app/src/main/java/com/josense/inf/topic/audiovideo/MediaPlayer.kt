package com.josense.inf.topic.audiovideo

import android.media.MediaPlayer
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay

internal suspend fun playWithMediaPlayer(file: File, progress: (Int, Int) -> Unit) {
    val player = MediaPlayer()
    val prepared = CompletableDeferred<Unit>()
    val finished = CompletableDeferred<Unit>()
    try {
        player.setOnErrorListener { _, what, extra ->
            val error = IllegalStateException("解码失败 ($what, $extra)")
            prepared.completeExceptionally(error)
            finished.completeExceptionally(error)
            true
        }
        player.setOnCompletionListener { finished.complete(Unit) }
        player.setOnPreparedListener { prepared.complete(Unit) }
        file.inputStream().use { player.setDataSource(it.fd) }
        player.prepareAsync()
        prepared.await()
        val duration = player.duration
        player.start()
        while (!finished.isCompleted) {
            progress(player.currentPosition, duration)
            delay(100)
        }
        finished.await()
    } finally {
        player.release()
    }
}
