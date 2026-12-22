package com.example.whistletranscribe.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavHeaderTest {

    @Test
    fun writesMonoPcmHeaderWithCorrectLengthsAndRate() {
        val file = File.createTempFile("wav-header", ".wav")

        try {
            writePcmWavHeader(file, audioLength = 32_000, sampleRate = 16_000)

            val header = file.readBytes()
            val values = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(44, header.size)
            assertArrayEquals("RIFF".toByteArray(), header.copyOfRange(0, 4))
            assertEquals(32_036, values.getInt(4))
            assertEquals(1, values.getShort(22).toInt())
            assertEquals(16_000, values.getInt(24))
            assertEquals(32_000, values.getInt(40))
        } finally {
            file.delete()
        }
    }
}
