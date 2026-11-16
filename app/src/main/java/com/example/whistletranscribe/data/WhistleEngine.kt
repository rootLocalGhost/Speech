package com.example.whistletranscribe.data

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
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
    }

    private var modelFile: File? = null
    private var executableFile: File? = null

    suspend fun initialize(): Boolean = withContext(Dispatchers.IO) {
        try {
            // 1. Prepare model file
            val targetModel = File(context.filesDir, MODEL_NAME)
            if (!targetModel.exists() || targetModel.length() < 1000) {
                Log.d(TAG, "Copying $MODEL_NAME from assets to ${targetModel.absolutePath}...")
                context.assets.open(MODEL_NAME).use { input ->
                    FileOutputStream(targetModel).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            modelFile = targetModel
            Log.d(TAG, "Model ready: ${targetModel.absolutePath} (${targetModel.length()} bytes)")

            // 2. Prepare executable binary
            val nativeLibDir = File(context.applicationInfo.nativeLibraryDir)
            val nativeLib = File(nativeLibDir, ENGINE_SO_NAME)
            val copiedBin = File(context.filesDir, RUNNER_NAME)

            if (nativeLib.exists() && nativeLib.canExecute()) {
                executableFile = nativeLib
                Log.d(TAG, "Using native executable from jniLibs: ${nativeLib.absolutePath}")
            } else {
                if (!copiedBin.exists() || copiedBin.length() < 1000) {
                    if (nativeLib.exists() && nativeLib.length() > 1000) {
                        nativeLib.copyTo(copiedBin, overwrite = true)
                    } else {
                        context.assets.open(ENGINE_SO_NAME).use { input ->
                            FileOutputStream(copiedBin).use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                }
                copiedBin.setExecutable(true, false)
                executableFile = copiedBin
                Log.d(TAG, "Using engine executable: ${copiedBin.absolutePath} (${copiedBin.length()} bytes)")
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
        try {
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

            if (!language.isNullOrBlank() && language != "auto") {
                cmd.add("--audio-language")
                cmd.add(language)
            }

            Log.d(TAG, "Executing: ${cmd.joinToString(" ")}")
            val process = ProcessBuilder(cmd)
                .redirectErrorStream(false)
                .start()

            val (stdout, stderr, exitCode) = coroutineScope {
                val stdoutDeferred = async(Dispatchers.IO) {
                    process.inputStream.bufferedReader().use { it.readText() }
                }
                val stderrDeferred = async(Dispatchers.IO) {
                    process.errorStream.bufferedReader().use { it.readText() }
                }
                val code = process.waitFor()
                Triple(stdoutDeferred.await(), stderrDeferred.await(), code)
            }

            Log.d(TAG, "Process exited with $exitCode. stdout: $stdout, stderr: $stderr")

            if (exitCode != 0 && stdout.isBlank()) {
                return@withContext Result.failure(
                    RuntimeException("Engine exited with code $exitCode: $stderr")
                )
            }

            // Parse json from stdout
            val trimmedOut = stdout.trim()
            val jsonIndex = trimmedOut.indexOf('{')
            if (jsonIndex == -1) {
                return@withContext Result.failure(
                    RuntimeException("No JSON output received from engine: $stdout $stderr")
                )
            }

            val jsonString = trimmedOut.substring(jsonIndex)
            val json = JSONObject(jsonString)

            val text = json.optString("text", "")
            val detectedLang = json.optString("language", language ?: "en")
            val ttftMs = json.optDouble("ttft_ms", 0.0)
            val decodeTps = json.optDouble("decode_tps", 0.0)

            val wordsList = mutableListOf<WordTimestamp>()
            val wordsArray = json.optJSONArray("words")
            if (wordsArray != null) {
                for (i in 0 until wordsArray.length()) {
                    val wObj = wordsArray.getJSONObject(i)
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

            val result = TranscriptionResult(
                title = title,
                text = text,
                language = detectedLang,
                ttftMs = ttftMs,
                decodeTps = decodeTps,
                words = wordsList,
                audioPath = audioPath
            )
            Result.success(result)
        } catch (e: Exception) {
            Log.e(TAG, "Transcription failed", e)
            Result.failure(e)
        }
    }
}
