package com.zunvora.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zunvoraPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "zunvora_settings")

data class UserSettings(
    val languageCode: String = "ar",
    val darkMode: Boolean = true,
    val fcmEnabled: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FCM_ENABLED = booleanPreferencesKey("fcm_enabled")
    }

    val settingsFlow: Flow<UserSettings> = context.zunvoraPrefsDataStore.data.map { prefs ->
        UserSettings(
            languageCode = prefs[Keys.LANGUAGE] ?: "ar",
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            fcmEnabled = prefs[Keys.FCM_ENABLED] ?: true
        )
    }

    suspend fun setLanguage(code: String) {
        val normalized = if (code == "en") "en" else "ar"
        context.zunvoraPrefsDataStore.edit { it[Keys.LANGUAGE] = normalized }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.zunvoraPrefsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setFcmEnabled(enabled: Boolean) {
        context.zunvoraPrefsDataStore.edit { it[Keys.FCM_ENABLED] = enabled }
    }
}
