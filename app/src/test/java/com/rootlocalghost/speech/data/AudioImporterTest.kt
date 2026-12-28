package com.rootlocalghost.speech.data

import android.content.ContextWrapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioImporterTest {

    private val importer = AudioImporter(ContextWrapper(null))

    @Test
    fun sanitizeFileName_removesPathTraversalAndUnsafeChars() {
        val cleaned = importer.sanitizeFileName("../../etc/evil name;rm.wav")
        assertFalse(cleaned.contains("/"))
        assertFalse(cleaned.contains(".."))
        assertFalse(cleaned.contains(";"))
        assertTrue(cleaned.endsWith(".wav"))
    }

    @Test
    fun sanitizeFileName_handlesBlankInput() {
        assertEquals("audio_import", importer.sanitizeFileName("..."))
    }

    @Test
    fun resampleTo16kMono_handlesEmptyInputSafely() {
        val output = importer.resampleTo16kMono(ByteArray(0), 48_000, 2)
        assertEquals(0, output.size)
    }

    @Test
    fun resampleTo16kMono_handlesInvalidChannelsSafely() {
        val output = importer.resampleTo16kMono(ByteArray(4), 16_000, 0)
        assertEquals(0, output.size)
    }
}
