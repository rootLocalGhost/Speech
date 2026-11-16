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
import java.io.RandomAccessFile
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
        val originalName: String,
        val sizeBytes: Long
    )

    suspend fun importUri(uri: Uri): Result<ImportedAudio> = withContext(Dispatchers.IO) {
        try {
            var fileName = "imported_${System.currentTimeMillis()}"
            var fileSize = 0L

            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) fileName = cursor.getString(nameIndex)
                    if (sizeIndex != -1) fileSize = cursor.getLong(sizeIndex)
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
                        originalName = fileName,
                        sizeBytes = tempSourceFile.length()
                    )
                )
            }

            // For non-wav files (m4a, mp3, aac, etc.), decode to 16kHz mono WAV using MediaCodec
            val convertedWav = File(context.cacheDir, "decoded_${System.currentTimeMillis()}.wav")
            val decodeSuccess = decodeToWav(tempSourceFile, convertedWav)

            if (decodeSuccess && convertedWav.exists() && convertedWav.length() > 44) {
                tempSourceFile.delete()
                Result.success(
                    ImportedAudio(
                        file = convertedWav,
                        originalName = fileName,
                        sizeBytes = convertedWav.length()
                    )
                )
            } else {
                // If decoding fails, try passing source file directly
                Result.success(
                    ImportedAudio(
                        file = tempSourceFile,
                        originalName = fileName,
                        sizeBytes = tempSourceFile.length()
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

                        // Convert to mono 16kHz if needed
                        val pcm16 = resampleTo16kMono(chunk, srcSampleRate, srcChannels)
                        fos.write(pcm16)
                        totalPcmBytes += pcm16.size

                        codec.releaseOutputBuffer(outIndex, false)
                        outIndex = codec.dequeueOutputBuffer(info, 10000)
                    }
                }

                writeWavHeader(outputFile, totalPcmBytes)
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

        // 1. Downmix to mono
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

        // 2. Linear resample to 16kHz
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

    private fun writeWavHeader(file: File, totalAudioLen: Long) {
        val totalDataLen = totalAudioLen + 36
        val channels = 1
        val byteRate = TARGET_SAMPLE_RATE * channels * 2
        val header = ByteArray(44)

        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (TARGET_SAMPLE_RATE and 0xff).toByte()
        header[25] = ((TARGET_SAMPLE_RATE shr 8) and 0xff).toByte()
        header[26] = ((TARGET_SAMPLE_RATE shr 16) and 0xff).toByte()
        header[27] = ((TARGET_SAMPLE_RATE shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * 2).toByte()
        header[33] = 0
        header[34] = 16
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (totalAudioLen and 0xff).toByte()
        header[41] = ((totalAudioLen shr 8) and 0xff).toByte()
        header[42] = ((totalAudioLen shr 16) and 0xff).toByte()
        header[43] = ((totalAudioLen shr 24) and 0xff).toByte()

        RandomAccessFile(file, "rw").use { raf ->
            raf.seek(0)
            raf.write(header)
        }
    }
}
