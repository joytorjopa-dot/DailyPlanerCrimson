package com.example.planner.data

import android.content.Context
import com.example.planner.domain.ReminderOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Настройки уведомлений. */
data class AppSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    /** Напоминания, которые подставляются по умолчанию в новую задачу (минуты «за сколько»). */
    val defaultOffsets: List<Int> = listOf(0)
)

/** Хранение настроек в SharedPreferences + реактивный StateFlow для UI. */
class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("planner_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun current(): AppSettings = _settings.value

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _settings.value = read()
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply()
        _settings.value = read()
    }

    fun setDefaultOffsets(offsets: Collection<Int>) {
        prefs.edit().putString(KEY_DEFAULT_OFFSETS, ReminderOptions.encode(offsets)).apply()
        _settings.value = read()
    }

    private fun read() = AppSettings(
        soundEnabled = prefs.getBoolean(KEY_SOUND, true),
        vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
        defaultOffsets = ReminderOptions.decode(prefs.getString(KEY_DEFAULT_OFFSETS, "0") ?: "0")
    )

    private companion object {
        const val KEY_SOUND = "sound"
        const val KEY_VIBRATION = "vibration"
        const val KEY_DEFAULT_OFFSETS = "default_offsets"
    }
}
