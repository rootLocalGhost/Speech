package com.rootlocalghost.speech.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Stores transcript history in app-private JSON storage.
 * Writes use a temp file and atomic rename to prevent corruption.
 */
class TranscriptStore(private val context: Context) {

    companion object {
        private const val TAG = "TranscriptStore"
        private const val STORE_FILE_NAME = "transcripts.json"
        private const val TEMP_FILE_NAME = "transcripts.json.tmp"
    }

    private fun storeFile(): File = File(context.filesDir, STORE_FILE_NAME)

    suspend fun load(): List<TranscriptionResult> = withContext(Dispatchers.IO) {
        val file = storeFile()
        if (!file.exists()) return@withContext emptyList()

        return@withContext try {
            val array = JSONArray(file.readText())
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val wordsArray = obj.optJSONArray("words")
                    val words = if (wordsArray != null) {
                        buildList(wordsArray.length()) {
                            for (w in 0 until wordsArray.length()) {
                                val wObj = wordsArray.optJSONObject(w) ?: continue
                                add(
                                    WordTimestamp(
                                        word = wObj.optString("word", ""),
                                        start = wObj.optDouble("start", 0.0),
                                        end = wObj.optDouble("end", 0.0),
                                        probability = wObj.optDouble("probability", 1.0)
                                    )
                                )
                            }
                        }
                    } else {
                        emptyList()
                    }

                    add(
                        TranscriptionResult(
                            id = obj.optString("id"),
                            title = obj.optString("title", "Recording"),
                            text = obj.optString("text", ""),
                            language = obj.optString("language", "en"),
                            ttftMs = obj.optDouble("ttftMs", 0.0),
                            decodeTps = obj.optDouble("decodeTps", 0.0),
                            words = words,
                            audioPath = "",
                            durationSeconds = obj.optDouble("durationSeconds", 0.0),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read transcript store", e)
            emptyList()
        }
    }

    suspend fun save(items: List<TranscriptionResult>) = withContext(Dispatchers.IO) {
        try {
            val array = JSONArray()
            items.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("text", item.text)
                    put("language", item.language)
                    put("ttftMs", item.ttftMs)
                    put("decodeTps", item.decodeTps)
                    put("durationSeconds", item.durationSeconds)
                    put("timestamp", item.timestamp)
                    val wordsArray = JSONArray()
                    item.words.forEach { w ->
                        wordsArray.put(
                            JSONObject().apply {
                                put("word", w.word)
                                put("start", w.start)
                                put("end", w.end)
                                put("probability", w.probability)
                            }
                        )
                    }
                    put("words", wordsArray)
                }
                array.put(obj)
            }

            val tempFile = File(context.filesDir, TEMP_FILE_NAME)
            val targetFile = storeFile()
            tempFile.writeText(array.toString())
            if (!tempFile.renameTo(targetFile)) {
                targetFile.writeText(array.toString())
                tempFile.delete()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save transcript store", e)
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        runCatching {
            storeFile().delete()
            File(context.filesDir, TEMP_FILE_NAME).delete()
        }
    }
}
