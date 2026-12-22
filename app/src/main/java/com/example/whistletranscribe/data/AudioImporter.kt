package com.example.whistletranscribe.data

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import androidx.compose.runtime.Immutable
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AudioImporter(private val context: Context) {

    companion object {
        private const val TAG = "AudioImporter"
        private const val TARGET_SAMPLE_RATE = 16000
    }

    @Immutable
    data class ImportedAudio(
        val file: File,
        val originalName: String
    )

    suspend fun importUri(uri: Uri): Result<ImportedAudio> = withContext(Dispatchers.IO) {
        try {
            var fileName = "imported_${System.currentTimeMillis()}"

            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) fileName = cursor.getString(nameIndex)
                }
            }

            val tempSourceFile = File(context.cacheDir, "temp_upload_${System.currentTimeMillis()}_$fileName")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempSourceFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Could not open input stream for $uri"))

            if (fileName.lowercase().endsWith(".wav")) {
                return@withContext Result.success(
                    ImportedAudio(
                        file = tempSourceFile,
                        originalName = fileName
                    )
                )
            }

            // Decode to 16 kHz mono WAV when a platform codec is available.
            val convertedWav = File(context.cacheDir, "decoded_${System.currentTimeMillis()}.wav")
            val decodeSuccess = decodeToWav(tempSourceFile, convertedWav)

            if (decodeSuccess && convertedWav.exists() && convertedWav.length() > 44) {
                tempSourceFile.delete()
                Result.success(
                    ImportedAudio(
                        file = convertedWav,
                        originalName = fileName
                    )
                )
            } else {
                // Keep the original file when platform decoding fails.
                Result.success(
                    ImportedAudio(
                        file = tempSourceFile,
                        originalName = fileName
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to import audio from $uri", e)
            Result.failure(e)
        }
    }

    private fun decodeToWav(sourceFile: File, outputFile: File): Boolean {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null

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
                extractor.release()
                return false
            }

            extractor.selectTrack(audioTrackIndex)
            val mime = inputFormat.getString(MediaFormat.KEY_MIME)!!
            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(inputFormat, null, null, 0)
            codec.start()

            val srcSampleRate = inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val srcChannels = inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

            FileOutputStream(outputFile).use { fos ->
                fos.write(ByteArray(44)) // WAV header placeholder
                val info = MediaCodec.BufferInfo()
                var isEOS = false
                var totalPcmBytes = 0L

                while (!isEOS) {
                    val inIndex = codec.dequeueInputBuffer(10000)
                    if (inIndex >= 0) {
                        val inBuffer = codec.getInputBuffer(inIndex)!!
                        val sampleSize = extractor.readSampleData(inBuffer, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            isEOS = true
                        } else {
                            codec.queueInputBuffer(inIndex, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }

                    var outIndex = codec.dequeueOutputBuffer(info, 10000)
                    while (outIndex >= 0) {
                        val outBuffer = codec.getOutputBuffer(outIndex)!!
                        val chunk = ByteArray(info.size)
                        outBuffer.get(chunk)
                        outBuffer.clear()

                        val pcm16 = resampleTo16kMono(chunk, srcSampleRate, srcChannels)
                        fos.write(pcm16)
                        totalPcmBytes += pcm16.size

                        codec.releaseOutputBuffer(outIndex, false)
                        outIndex = codec.dequeueOutputBuffer(info, 10000)
                    }
                }

                writePcmWavHeader(outputFile, totalPcmBytes, TARGET_SAMPLE_RATE)
            }

            true
        } catch (e: Exception) {
            Log.e(TAG, "Audio decode error", e)
            false
        } finally {
            codec?.stop()
            codec?.release()
            extractor.release()
        }
    }

    private fun resampleTo16kMono(inputPcm: ByteArray, sampleRate: Int, channels: Int): ByteArray {
        val shortBuffer = ByteBuffer.wrap(inputPcm).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val totalSamples = shortBuffer.remaining()
        val frames = totalSamples / channels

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
        val resampled = ShortArray(targetLength)
        val ratio = sampleRate.toDouble() / TARGET_SAMPLE_RATE

        for (i in 0 until targetLength) {
            val srcIdx = (i * ratio).toInt().coerceIn(0, frames - 1)
            resampled[i] = monoSamples[srcIdx]
        }

        val outBuffer = ByteBuffer.allocate(targetLength * 2).order(ByteOrder.LITTLE_ENDIAN)
        resampled.forEach { outBuffer.putShort(it) }
        return outBuffer.array()
    }

}
