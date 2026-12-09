package com.zad.dhakireen.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(val themeMode: ThemeMode = ThemeMode.SYSTEM, val vibrate: Boolean = true)

class SettingsStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val vibrateKey = booleanPreferencesKey("vibrate")

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            themeMode = p[themeKey]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            vibrate = p[vibrateKey] ?: true,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) { context.dataStore.edit { it[themeKey] = mode.name } }
    suspend fun setVibrate(on: Boolean) { context.dataStore.edit { it[vibrateKey] = on } }
}
