package com.example.core.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AppLanguage
import com.example.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mindVerseDataStore by preferencesDataStore(name = "mindverse_settings")

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val onboardingSeen: Boolean = false,
)

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language_code")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val MUSIC = booleanPreferencesKey("music_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
    }

    val settingsFlow: Flow<UserSettings> = context.mindVerseDataStore.data.map { prefs ->
        UserSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME] ?: ThemeMode.DARK.key),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code),
            soundEnabled = prefs[Keys.SOUND] ?: true,
            musicEnabled = prefs[Keys.MUSIC] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            onboardingSeen = prefs[Keys.ONBOARDING_SEEN] ?: false,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.mindVerseDataStore.edit { it[Keys.THEME] = mode.key }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.mindVerseDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.mindVerseDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.mindVerseDataStore.edit { it[Keys.MUSIC] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.mindVerseDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setOnboardingSeen(seen: Boolean) {
        context.mindVerseDataStore.edit { it[Keys.ONBOARDING_SEEN] = seen }
    }

    suspend fun clearAll() {
        context.mindVerseDataStore.edit { it.clear() }
    }
}
