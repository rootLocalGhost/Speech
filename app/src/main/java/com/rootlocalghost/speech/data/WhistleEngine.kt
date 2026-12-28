package com.rootlocalghost.speech.data

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

@Immutable
data class WordTimestamp(
    val word: String,
    val start: Double,
    val end: Double,
    val probability: Double
)

@Immutable
data class TranscriptionResult(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "Recording",
    val text: String,
    val language: String,
    val ttftMs: Double,
    val decodeTps: Double,
    val words: List<WordTimestamp> = emptyList(),
    val audioPath: String = "",
    val durationSeconds: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

class WhistleEngine(private val context: Context) {

    companion object {
        private const val TAG = "WhistleEngine"
        private const val MODEL_NAME = "whistle.cact"
        private const val ENGINE_SO_NAME = "libwhistle_engine.so"
        private const val RUNNER_NAME = "whistle_runner"
        private const val TRANSCRIBE_TIMEOUT_MS = 180_000L

        internal val ALLOWED_LANGUAGES = setOf(
            "en", "es", "fr", "de", "ja", "zh", "ko", "hi", "bn", "ar", "pt"
        )
    }

    private var modelFile: File? = null
    private var executableFile: File? = null

    suspend fun initialize(): Boolean = withContext(Dispatchers.IO) {
        try {
            val targetModel = File(context.filesDir, MODEL_NAME)
            if (!targetModel.exists() || targetModel.length() < 1000L) {
                context.assets.open(MODEL_NAME).use { input ->
                    FileOutputStream(targetModel).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            modelFile = targetModel

            val nativeLibDir = File(context.applicationInfo.nativeLibraryDir)
            val nativeLib = File(nativeLibDir, ENGINE_SO_NAME)
            val copiedBin = File(context.filesDir, RUNNER_NAME)

            if (nativeLib.exists() && nativeLib.canExecute()) {
                executableFile = nativeLib
            } else if (nativeLib.exists() && nativeLib.length() > 1000L) {
                if (!copiedBin.exists() || copiedBin.length() != nativeLib.length()) {
                    nativeLib.copyTo(copiedBin, overwrite = true)
                }
                copiedBin.setExecutable(true, true)
                executableFile = copiedBin
            } else {
                Log.e(TAG, "Native engine library not found in $nativeLibDir")
                return@withContext false
            }

            true
        } catch (e: Exception) {
            Log.e(TAG, "Initialization error", e)
            false
        }
    }

    suspend fun transcribe(
        audioFile: File,
        language: String? = null,
        title: String = audioFile.nameWithoutExtension
    ): Result<TranscriptionResult> = withContext(Dispatchers.IO) {
        var process: Process? = null
        try {
            if (!audioFile.exists() || audioFile.length() <= 44L) {
                return@withContext Result.failure(IllegalArgumentException("Audio file is missing or empty."))
            }

            if (modelFile == null || executableFile == null) {
                val initOk = initialize()
                if (!initOk) {
                    return@withContext Result.failure(IllegalStateException("Failed to initialize Whistle engine."))
                }
            }

            val execPath = executableFile!!.absolutePath
            val modelPath = modelFile!!.absolutePath
            val audioPath = audioFile.absolutePath

            val cmd = mutableListOf(
                execPath,
                "--model", modelPath,
                "--audio", audioPath,
                "--audio-word-timestamps"
            )

            // Reject unexpected values before passing arguments to the native binary.
            if (!language.isNullOrBlank() && language != "auto") {
                if (language !in ALLOWED_LANGUAGES) {
                    return@withContext Result.failure(IllegalArgumentException("Unsupported language code: $language"))
                }
                cmd.add("--audio-language")
                cmd.add(language)
            }

            val started = ProcessBuilder(cmd)
                .redirectErrorStream(false)
                .start()
            process = started

            val output = withTimeoutOrNull(TRANSCRIBE_TIMEOUT_MS) {
                coroutineScope {
                    val stdoutDeferred = async(Dispatchers.IO) {
                        started.inputStream.bufferedReader().use { it.readText() }
                    }
                    val stderrDeferred = async(Dispatchers.IO) {
                        started.errorStream.bufferedReader().use { it.readText() }
                    }
                    val exitCode = started.waitFor()
                    Triple(stdoutDeferred.await(), stderrDeferred.await(), exitCode)
                }
            } ?: run {
                forceStop(started)
                return@withContext Result.failure(IllegalStateException("Transcription timed out."))
            }

            val (stdout, stderr, exitCode) = output

            if (exitCode != 0 && stdout.isBlank()) {
                return@withContext Result.failure(
                    RuntimeException("Engine exited with code $exitCode: ${stderr.take(300)}")
                )
            }

            val trimmedOut = stdout.trim()
            val jsonIndex = trimmedOut.indexOf('{')
            if (jsonIndex == -1) {
                return@withContext Result.failure(
                    RuntimeException("No JSON output received from engine.")
                )
            }

            val json = JSONObject(trimmedOut.substring(jsonIndex))
            val text = json.optString("text", "")
            val detectedLang = json.optString("language", language ?: "en")
            val ttftMs = json.optDouble("ttft_ms", 0.0)
            val decodeTps = json.optDouble("decode_tps", 0.0)

            val wordsList = mutableListOf<WordTimestamp>()
            val wordsArray = json.optJSONArray("words")
            if (wordsArray != null) {
                for (i in 0 until wordsArray.length()) {
                    val wObj = wordsArray.optJSONObject(i) ?: continue
                    wordsList.add(
                        WordTimestamp(
                            word = wObj.optString("word", ""),
                            start = wObj.optDouble("start", 0.0),
                            end = wObj.optDouble("end", 0.0),
                            probability = wObj.optDouble("probability", 1.0)
                        )
                    )
                }
            }

            val durationSec = wordsList.lastOrNull()?.end ?: 0.0
            Result.success(
                TranscriptionResult(
                    title = title,
                    text = text,
                    language = detectedLang,
                    ttftMs = ttftMs,
                    decodeTps = decodeTps,
                    words = wordsList,
                    audioPath = "",
                    durationSeconds = durationSec
                )
            )
        } catch (e: Exception) {
            process?.let(::forceStop)
            Log.e(TAG, "Transcription failed", e)
            Result.failure(e)
        } finally {
            process?.destroy()
        }
    }

    private fun forceStop(process: Process) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            process.destroyForcibly()
        } else {
            process.destroy()
        }
    }
}
