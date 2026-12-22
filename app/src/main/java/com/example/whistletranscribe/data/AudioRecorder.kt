package com.example.whistletranscribe.data

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AudioRecorder(private val context: Context) {

    companion object {
        private const val TAG = "AudioRecorder"
        const val SAMPLE_RATE = 16000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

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
    fun startRecording(): File? {
        if (_isRecording.value) return null

        val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
            .coerceAtLeast(SAMPLE_RATE * 2)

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
        _isRecording.value = true
        _durationSeconds.value = 0

        recordingJob = scope.launch {
            record.startRecording()
            val startTime = System.currentTimeMillis()

            FileOutputStream(outputFile).use { fos ->
                fos.write(ByteArray(44))

                val buffer = ShortArray(1024)
                var totalBytesWritten = 0L

                while (_isRecording.value) {
                    val read = record.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sumAmp = 0.0
                        val byteBuffer = ByteBuffer.allocate(read * 2).order(ByteOrder.LITTLE_ENDIAN)
                        for (i in 0 until read) {
                            val sample = buffer[i]
                            byteBuffer.putShort(sample)
                            sumAmp += sample * sample
                        }
                        val rms = Math.sqrt(sumAmp / read)
                        val normalizedAmp = (rms / 32768.0).toFloat().coerceIn(0f, 1f)
                        if (kotlin.math.abs(normalizedAmp - _amplitude.value) >= 0.015f) {
                            _amplitude.value = normalizedAmp
                        }

                        fos.write(byteBuffer.array(), 0, read * 2)
                        totalBytesWritten += read * 2
                    }

                    val newSecs = ((System.currentTimeMillis() - startTime) / 1000).toInt()
                    if (newSecs != _durationSeconds.value) {
                        _durationSeconds.value = newSecs
                    }
                }

                writePcmWavHeader(outputFile, totalBytesWritten, SAMPLE_RATE)
            }
        }

        return outputFile
    }

    fun stopRecording(): File? {
        if (!_isRecording.value) return null
        _isRecording.value = false
        _amplitude.value = 0f

        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping AudioRecord", e)
        }
        audioRecord = null
        recordingJob?.cancel()

        return currentOutputFile
    }

}
