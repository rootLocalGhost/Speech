package com.rootlocalghost.speech.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.speechSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "speech_settings"
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    BLACK
}

enum class AppFontOption(val label: String, val description: String) {
    GOOGLE_SANS_FLEX("Google Sans Flex", "Rounded default font"),
    PLUS_JAKARTA_SANS("Plus Jakarta Sans", "Clean geometric heading font"),
    INTER("Inter", "Balanced neutral reading font"),
    JETBRAINS_MONO("JetBrains Mono", "Crisp monospace font"),
    SYSTEM("System", "Your device default font")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontOption: AppFontOption = AppFontOption.GOOGLE_SANS_FLEX,
    val isDynamicColorEnabled: Boolean = false,
    val selectedLanguage: String = "en",
    val isAutoCopyEnabled: Boolean = true,
    val vadSensitivity: Float = 0.75f,
    val timestampMode: String = "word"
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_OPTION = stringPreferencesKey("font_option")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val LANGUAGE = stringPreferencesKey("selected_language")
        val AUTO_COPY = booleanPreferencesKey("auto_copy")
        val VAD_SENSITIVITY = floatPreferencesKey("vad_sensitivity")
        val TIMESTAMP_MODE = stringPreferencesKey("timestamp_mode")
    }

    val settingsFlow: Flow<UserSettings> = context.speechSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserSettings(
                themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                    runCatching { ThemeMode.valueOf(name) }.getOrNull()
                } ?: ThemeMode.SYSTEM,
                fontOption = prefs[Keys.FONT_OPTION]?.let { name ->
                    runCatching { AppFontOption.valueOf(name) }.getOrNull()
                } ?: AppFontOption.GOOGLE_SANS_FLEX,
                isDynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
                selectedLanguage = prefs[Keys.LANGUAGE] ?: "en",
                isAutoCopyEnabled = prefs[Keys.AUTO_COPY] ?: true,
                vadSensitivity = (prefs[Keys.VAD_SENSITIVITY] ?: 0.75f).coerceIn(0.1f, 1.0f),
                timestampMode = prefs[Keys.TIMESTAMP_MODE] ?: "word"
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.speechSettingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFontOption(option: AppFontOption) {
        context.speechSettingsDataStore.edit { it[Keys.FONT_OPTION] = option.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.speechSettingsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setLanguage(language: String) {
        context.speechSettingsDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setAutoCopy(enabled: Boolean) {
        context.speechSettingsDataStore.edit { it[Keys.AUTO_COPY] = enabled }
    }

    suspend fun setVadSensitivity(value: Float) {
        context.speechSettingsDataStore.edit { it[Keys.VAD_SENSITIVITY] = value.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setTimestampMode(mode: String) {
        context.speechSettingsDataStore.edit { it[Keys.TIMESTAMP_MODE] = mode }
    }
}
