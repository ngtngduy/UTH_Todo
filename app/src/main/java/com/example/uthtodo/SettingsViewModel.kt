package com.example.uthtodo

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.uthtodo.ui.theme.AppAccent
import com.example.uthtodo.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val accent: AppAccent = AppAccent.BLUE,
    val remindEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val dailySummaryEnabled: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            themeMode = AppThemeMode.fromId(prefs.getString(KEY_THEME, AppThemeMode.LIGHT.id)),
            accent = AppAccent.fromId(prefs.getString(KEY_ACCENT, AppAccent.BLUE.id)),
            remindEnabled = prefs.getBoolean(KEY_REMIND, true),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            dailySummaryEnabled = prefs.getBoolean(KEY_SUMMARY, false)
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.id).apply()
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setAccent(accent: AppAccent) {
        prefs.edit().putString(KEY_ACCENT, accent.id).apply()
        _uiState.update { it.copy(accent = accent) }
    }

    fun setRemindEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMIND, enabled).apply()
        _uiState.update { it.copy(remindEnabled = enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun setDailySummaryEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SUMMARY, enabled).apply()
        _uiState.update { it.copy(dailySummaryEnabled = enabled) }
    }

    companion object {
        private const val PREFS_NAME = "uth_todo_settings"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_ACCENT = "accent_color"
        private const val KEY_REMIND = "notify_remind"
        private const val KEY_SOUND = "notify_sound"
        private const val KEY_SUMMARY = "notify_summary"
    }
}
