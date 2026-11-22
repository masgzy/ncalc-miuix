package io.github.masgzy.ncalcplus.data

import android.content.Context
import io.github.masgzy.ncalcplus.ThemeMode

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("anything_settings", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() {
            val name = prefs.getString(KEY_THEME, null) ?: return ThemeMode.SYSTEM
            return runCatching { ThemeMode.valueOf(name) }.getOrDefault(ThemeMode.SYSTEM)
        }
        set(value) = prefs.edit().putString(KEY_THEME, value.name).apply()

    var vibration: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION, false)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATION, value).apply()

    private companion object {
        const val KEY_THEME = "theme"
        const val KEY_VIBRATION = "vibration"
    }
}
