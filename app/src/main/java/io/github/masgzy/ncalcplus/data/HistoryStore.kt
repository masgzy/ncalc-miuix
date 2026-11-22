package io.github.masgzy.ncalcplus.data

import android.content.Context
import io.github.masgzy.ncalcplus.HistoryEntry
import org.json.JSONArray
import org.json.JSONObject

/** Calculation history persisted as JSON in SharedPreferences (org.json is built into Android). */
class HistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences("anything_history", Context.MODE_PRIVATE)

    fun load(): List<HistoryEntry> = try {
        val array = JSONArray(prefs.getString(KEY_ENTRIES, "[]") ?: "[]")
        (0 until array.length()).mapNotNull { i ->
            val entry = array.optJSONObject(i) ?: return@mapNotNull null
            HistoryEntry(
                expression = entry.getString("e"),
                result = entry.getString("r"),
                time = entry.getLong("t"),
            )
        }
    } catch (t: Throwable) {
        emptyList()
    }

    fun save(entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("e", entry.expression)
                    .put("r", entry.result)
                    .put("t", entry.time),
            )
        }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
    }
}
