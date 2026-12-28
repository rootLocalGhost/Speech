package com.rootlocalghost.speech.data

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AudioImporter(private val context: Context) {

    companion object {
        private const val TAG = "AudioImporter"
        private const val TARGET_SAMPLE_RATE = 16000
        private const val MAX_FILE_NAME_LENGTH = 80
        private const val CODEC_TIMEOUT_US = 10_000L
        private val UNSAFE_NAME_CHARS = Regex("[^A-Za-z0-9._-]")
    }

    @Immutable
    data class ImportedAudio(
        val file: File,
        val originalName: String
    )

    suspend fun importUri(uri: Uri): Result<ImportedAudio> = withContext(Dispatchers.IO) {
        var tempSourceFile: File? = null
        var convertedWav: File? = null

        try {
            var rawDisplayName = "imported_${System.currentTimeMillis()}"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex != -1) {
                    cursor.getString(nameIndex)?.takeIf { it.isNotBlank() }?.let {
                        rawDisplayName = it
                    }
                }
            }

            val safeName = sanitizeFileName(rawDisplayName)
            val cacheRoot = context.cacheDir.canonicalFile
            val source = File(cacheRoot, "temp_upload_${System.currentTimeMillis()}_$safeName").canonicalFile
            if (!source.path.startsWith(cacheRoot.path + File.separator)) {
                return@withContext Result.failure(SecurityException("Invalid import file name."))
            }
            tempSourceFile = source

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(source).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Could not open the selected audio file."))

            if (source.length() == 0L) {
                source.delete()
                return@withContext Result.failure(IllegalStateException("The selected audio file is empty."))
            }

            if (safeName.lowercase().endsWith(".wav")) {
                return@withContext Result.success(
                    ImportedAudio(
                        file = source,
                        originalName = rawDisplayName.substringAfterLast('/').substringAfterLast('\\')
                    )
                )
            }

            // Decode non-WAV audio to 16 kHz mono PCM WAV with platform codecs.
            val targetWav = File(cacheRoot, "decoded_${System.currentTimeMillis()}.wav").canonicalFile
            convertedWav = targetWav
            val decodeSuccess = decodeToWav(source, targetWav)
            source.delete()
            tempSourceFile = null

            if (decodeSuccess && targetWav.exists() && targetWav.length() > 44L) {
                Result.success(
                    ImportedAudio(
                        file = targetWav,
                        originalName = rawDisplayName.substringAfterLast('/').substringAfterLast('\\')
                    )
                )
            } else {
                targetWav.delete()
                Result.failure(
                    IllegalStateException("Could not decode this audio format. Use WAV, MP3, M4A, OGG, or FLAC.")
                )
            }
        } catch (e: Exception) {
            tempSourceFile?.delete()
            convertedWav?.delete()
            Log.e(TAG, "Failed to import audio from $uri", e)
            Result.failure(e)
        }
    }

    private fun decodeToWav(sourceFile: File, outputFile: File): Boolean {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var codecStarted = false

        return try {
            extractor.setDataSource(sourceFile.absolutePath)
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    inputFormat = format
                    break
                }
            }

            if (audioTrackIndex == -1 || inputFormat == null) {
                return false
            }

            extractor.selectTrack(audioTrackIndex)
            val mime = inputFormat.getString(MediaFormat.KEY_MIME) ?: return false
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(inputFormat, null, null, 0)
            codec.start()
            codecStarted = true

            var srcSampleRate = inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var srcChannels = inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

            FileOutputStream(outputFile).use { fos ->
                fos.write(ByteArray(44))
                val info = MediaCodec.BufferInfo()
                var inputDone = false
                var outputDone = false
                var totalPcmBytes = 0L

                while (!outputDone) {
                    if (!inputDone) {
                        val inIndex = codec.dequeueInputBuffer(CODEC_TIMEOUT_US)
                        if (inIndex >= 0) {
                            val inBuffer = codec.getInputBuffer(inIndex) ?: continue
                            val sampleSize = extractor.readSampleData(inBuffer, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(
                                    inIndex,
                                    0,
                                    0,
                                    0,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(
                                    inIndex,
                                    0,
                                    sampleSize,
                                    extractor.sampleTime,
                                    0
                                )
                                extractor.advance()
                            }
                        }
                    }

                    val outIndex = codec.dequeueOutputBuffer(info, CODEC_TIMEOUT_US)
                    when {
                        outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val newFormat = codec.outputFormat
                            if (newFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                                srcSampleRate = newFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            }
                            if (newFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                                srcChannels = newFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                            }
                        }

                        outIndex >= 0 -> {
                            if (info.size > 0) {
                                val outBuffer = codec.getOutputBuffer(outIndex)
                                if (outBuffer != null) {
                                    outBuffer.position(info.offset)
                                    outBuffer.limit(info.offset + info.size)
                                    val chunk = ByteArray(info.size)
                                    outBuffer.get(chunk)

                                    val pcm16 = resampleTo16kMono(chunk, srcSampleRate, srcChannels)
                                    if (pcm16.isNotEmpty()) {
                                        fos.write(pcm16)
                                        totalPcmBytes += pcm16.size
                                    }
                                }
                            }
                            codec.releaseOutputBuffer(outIndex, false)
                            if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                outputDone = true
                            }
                        }
                    }
                }

                if (totalPcmBytes <= 0L) return false
                writePcmWavHeader(outputFile, totalPcmBytes, TARGET_SAMPLE_RATE)
            }

            true
        } catch (e: Exception) {
            Log.e(TAG, "Audio decode error", e)
            false
        } finally {
            if (codecStarted) {
                runCatching { codec?.stop() }
            }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
        }
    }

    internal fun sanitizeFileName(rawName: String): String {
        val base = rawName.substringAfterLast('/').substringAfterLast('\\')
        val cleaned = UNSAFE_NAME_CHARS.replace(base, "_").trim('.').take(MAX_FILE_NAME_LENGTH)
        return cleaned.ifBlank { "audio_import" }
    }

    internal fun resampleTo16kMono(inputPcm: ByteArray, sampleRate: Int, channels: Int): ByteArray {
        if (inputPcm.isEmpty() || sampleRate <= 0 || channels <= 0) {
            return ByteArray(0)
        }

        val shortBuffer = ByteBuffer.wrap(inputPcm).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val totalSamples = shortBuffer.remaining()
        val frames = totalSamples / channels
        if (frames <= 0) {
            return ByteArray(0)
        }

        val monoSamples = ShortArray(frames)
        for (i in 0 until frames) {
            var sum = 0
            for (c in 0 until channels) {
                sum += shortBuffer.get(i * channels + c)
            }
            monoSamples[i] = (sum / channels).toShort()
        }

        if (sampleRate == TARGET_SAMPLE_RATE) {
            val byteBuffer = ByteBuffer.allocate(frames * 2).order(ByteOrder.LITTLE_ENDIAN)
            monoSamples.forEach { byteBuffer.putShort(it) }
            return byteBuffer.array()
        }

        val targetLength = ((frames.toDouble() * TARGET_SAMPLE_RATE) / sampleRate).toInt()
        if (targetLength <= 0) {
            return ByteArray(0)
        }

        val resampled = ShortArray(targetLength)
        val ratio = sampleRate.toDouble() / TARGET_SAMPLE_RATE
        val maxIdx = frames - 1

        for (i in 0 until targetLength) {
            val srcIdx = (i * ratio).toInt().coerceIn(0, maxIdx)
            resampled[i] = monoSamples[srcIdx]
        }

        val outBuffer = ByteBuffer.allocate(targetLength * 2).order(ByteOrder.LITTLE_ENDIAN)
        resampled.forEach { outBuffer.putShort(it) }
        return outBuffer.array()
    }
}
