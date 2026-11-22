package io.github.masgzy.ncalcplus

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.masgzy.ncalcplus.calc.Evaluator
import io.github.masgzy.ncalcplus.data.HistoryStore
import io.github.masgzy.ncalcplus.data.SettingsStore

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class HistoryEntry(val expression: String, val result: String, val time: Long)

/** App-wide state shared between screens (kept simple: no DI, no ViewModel library). */
class AppViewModel(context: Context) {

    private val settings = SettingsStore(context)
    private val historyStore = HistoryStore(context)

    val evaluator = Evaluator()

    var themeMode by mutableStateOf(settings.themeMode)
        private set
    var vibration by mutableStateOf(settings.vibration)
        private set
    var degreeMode by mutableStateOf(settings.degreeMode)
        private set
    var pendingExpression by mutableStateOf<String?>(null)
        private set

    val history = mutableStateListOf<HistoryEntry>()

    init {
        history.addAll(historyStore.load())
    }

    fun updateThemeMode(mode: ThemeMode) {
        themeMode = mode
        settings.themeMode = mode
    }

    fun updateVibration(enabled: Boolean) {
        vibration = enabled
        settings.vibration = enabled
    }

    fun updateDegreeMode(enabled: Boolean) {
        degreeMode = enabled
        settings.degreeMode = enabled
    }

    fun addHistory(expression: String, result: String) {
        history.add(0, HistoryEntry(expression, result, System.currentTimeMillis()))
        while (history.size > 100) history.removeAt(history.lastIndex)
        historyStore.save(history.toList())
    }

    fun clearHistory() {
        history.clear()
        historyStore.clear()
    }

    /** History -> Calculator hand-off. */
    fun useFromHistory(entry: HistoryEntry) {
        pendingExpression = entry.expression
    }

    fun consumePending(): String? {
        val pending = pendingExpression
        pendingExpression = null
        return pending
    }
}
