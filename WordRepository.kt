package com.sobhan.lexigate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WordEntry(val word: String, val meaning: String, val example: String = "")

class WordRepository(context: Context) {
    private val prefs = context.getSharedPreferences("lexigate_words", Context.MODE_PRIVATE)

    fun all(): List<WordEntry> {
        val raw = prefs.getString("custom_words", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val custom = (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            WordEntry(o.optString("word"), o.optString("meaning"), o.optString("example"))
        }
        return (builtIns + custom).distinctBy { it.word.lowercase() }
    }

    fun add(entry: WordEntry) {
        val arr = JSONArray(prefs.getString("custom_words", "[]") ?: "[]")
        arr.put(JSONObject().put("word", entry.word).put("meaning", entry.meaning).put("example", entry.example))
        prefs.edit().putString("custom_words", arr.toString()).apply()
    }

    suspend fun lookupOnline(word: String): WordEntry? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL("https://api.dictionaryapi.dev/api/v2/entries/en/${word.trim()}").openConnection() as HttpURLConnection)
            conn.connectTimeout = 5000
            conn.readTimeout = 5000
            conn.requestMethod = "GET"
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val root = JSONArray(text).optJSONObject(0) ?: return@withContext null
            val meaning = root.optJSONArray("meanings")?.optJSONObject(0)
            val definition = meaning?.optJSONArray("definitions")?.optJSONObject(0)?.optString("definition").orEmpty()
            if (definition.isBlank()) null else WordEntry(word, definition)
        } catch (_: Exception) { null }
    }

    companion object {
        val builtIns = listOf(
            WordEntry("achieve", "به دست آوردن؛ موفق شدن", "I want to achieve my goals."),
            WordEntry("curious", "کنجکاو", "She is curious about science."),
            WordEntry("improve", "بهبود دادن", "Practice can improve your English."),
            WordEntry("reliable", "قابل اعتماد", "He is a reliable friend."),
            WordEntry("brief", "کوتاه و مختصر", "Please give a brief answer."),
            WordEntry("consider", "در نظر گرفتن", "Consider the other option."),
            WordEntry("avoid", "اجتناب کردن", "Try to avoid mistakes."),
            WordEntry("confident", "با اعتمادبه‌نفس", "I feel confident today.")
        )
    }
}
