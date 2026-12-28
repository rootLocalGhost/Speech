package com.rootlocalghost.speech.data

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.sqrt

class AudioRecorder(private val context: Context) {

    companion object {
        private const val TAG = "AudioRecorder"
        const val SAMPLE_RATE = 16000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val READ_CHUNK_SAMPLES = 1024
    }

    @Volatile
    private var activeRecording = false
    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private val _durationSeconds = MutableStateFlow(0)
    val durationSeconds: StateFlow<Int> = _durationSeconds.asStateFlow()

    private var currentOutputFile: File? = null

    @SuppressLint("MissingPermission")
    fun startRecording(vadSensitivity: Float = 0.75f): File? {
        if (_isRecording.value) return null

        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        if (minBuffer <= 0) {
            Log.e(TAG, "Invalid minimum buffer size: $minBuffer")
            return null
        }
        val bufferSize = minBuffer.coerceAtLeast(SAMPLE_RATE * 2)

        val record = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create AudioRecord", e)
            return null
        }

        if (record.state != AudioRecord.STATE_INITIALIZED) {
            Log.e(TAG, "AudioRecord not initialized")
            record.release()
            return null
        }

        val outputFile = File(context.cacheDir, "record_${System.currentTimeMillis()}.wav")
        currentOutputFile = outputFile

        audioRecord = record
        activeRecording = true
        _isRecording.value = true
        _durationSeconds.value = 0
        _amplitude.value = 0f

        val noiseFloor = (1f - vadSensitivity.coerceIn(0.1f, 1.0f)) * 0.12f

        recordingJob = scope.launch {
            try {
                record.startRecording()
                val startTime = System.currentTimeMillis()
                val shortBuffer = ShortArray(READ_CHUNK_SAMPLES)
                val pcmBytes = ByteArray(READ_CHUNK_SAMPLES * 2)
                val byteBuffer = ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN)

                FileOutputStream(outputFile).use { fos ->
                    fos.write(ByteArray(44))
                    var totalBytesWritten = 0L

                    while (activeRecording) {
                        val read = record.read(shortBuffer, 0, shortBuffer.size)
                        if (read > 0) {
                            var sumAmp = 0.0
                            byteBuffer.clear()
                            for (i in 0 until read) {
                                val sample = shortBuffer[i]
                                byteBuffer.putShort(sample)
                                sumAmp += sample.toDouble() * sample.toDouble()
                            }
                            val rms = sqrt(sumAmp / read)
                            val rawAmp = (rms / 32768.0).toFloat().coerceIn(0f, 1f)
                            val gatedAmp = if (rawAmp < noiseFloor) 0f else rawAmp
                            if (abs(gatedAmp - _amplitude.value) >= 0.015f) {
                                _amplitude.value = gatedAmp
                            }

                            fos.write(pcmBytes, 0, read * 2)
                            totalBytesWritten += read * 2
                        }

                        val newSecs = ((System.currentTimeMillis() - startTime) / 1000).toInt()
                        if (newSecs != _durationSeconds.value) {
                            _durationSeconds.value = newSecs
                        }
                    }

                    fos.flush()
                    writePcmWavHeader(outputFile, totalBytesWritten, SAMPLE_RATE)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error during audio capture", e)
            } finally {
                runCatching { record.stop() }
                runCatching { record.release() }
                if (audioRecord === record) {
                    audioRecord = null
                }
                activeRecording = false
                _isRecording.value = false
                _amplitude.value = 0f
            }
        }

        return outputFile
    }

    /** Stops recording and waits until the WAV header is written. */
    suspend fun stopRecording(): File? = withContext(Dispatchers.IO) {
        if (!activeRecording && recordingJob == null) return@withContext null
        activeRecording = false
        _isRecording.value = false
        _amplitude.value = 0f

        recordingJob?.join()
        recordingJob = null

        val file = currentOutputFile
        currentOutputFile = null
        file?.takeIf { it.exists() && it.length() > 44L }
    }

    /** Cancels active recording and releases the coroutine scope. */
    fun release() {
        activeRecording = false
        _isRecording.value = false
        _amplitude.value = 0f
        runCatching { audioRecord?.stop() }
        runCatching { audioRecord?.release() }
        audioRecord = null
        scope.cancel()
    }
}
