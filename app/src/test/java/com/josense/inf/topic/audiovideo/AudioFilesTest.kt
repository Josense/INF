package com.josense.inf.topic.audiovideo

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AudioFilesTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun wavHasLittleEndianMonoHeaderAndPreservesSamples() {
        val file = folder.newFile()
        val data = byteArrayOf(0, 1, 2, 3)
        writeWav(file) { it.write(data) }

        val bytes = file.readBytes()
        val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals("RIFF", String(bytes, 0, 4))
        assertEquals(bytes.size - 8, header.getInt(4))
        assertEquals("WAVEfmt ", String(bytes, 8, 8))
        assertEquals(16, header.getInt(16))
        assertEquals(1, header.getShort(20).toInt())
        assertEquals(1, header.getShort(22).toInt())
        assertEquals(44_100, header.getInt(24))
        assertEquals(88_200, header.getInt(28))
        assertEquals(2, header.getShort(32).toInt())
        assertEquals(16, header.getShort(34).toInt())
        assertEquals("data", String(bytes, 36, 4))
        assertEquals(data.size, header.getInt(40))
        assertArrayEquals(data, bytes.copyOfRange(44, bytes.size))
    }

    @Test
    fun testToneContainsThreeSecondsOfNonSilentAudio() {
        val file = folder.newFile()
        writeTestTone(file)
        assertEquals(44L + 3 * 44_100 * 2, file.length())
        assertTrue(file.readBytes().drop(44).any { it != 0.toByte() })
    }

    @Test
    fun onlySuccessfulRecordingsReplacePreviousFile() = runBlocking {
        val file = File(folder.root, PCM_FILE)
        saveRecording(file) { it.writeText("previous") }
        val result = runCatching {
            saveRecording(file) { temp -> writeWav(temp) { } }
        }
        assertTrue(result.isFailure)
        assertEquals("previous", file.readText())
        assertEquals(listOf(file), folder.root.listFiles()!!.toList())
        saveRecording(file) { it.writeText("next") }
        assertEquals("next", file.readText())
    }
}
