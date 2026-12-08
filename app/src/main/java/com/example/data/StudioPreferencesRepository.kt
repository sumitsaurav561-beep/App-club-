package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "iconcraft_studio_prefs")

data class StudioPreferences(
    val setupCompleted: Boolean = false,
    val directLaunchMode: Boolean = false,
    val themeMode: String = "system"
)

class StudioPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.studioDataStore

    val preferencesFlow: Flow<StudioPreferences> = dataStore.data.map { prefs ->
        StudioPreferences(
            setupCompleted = prefs[KEY_SETUP_COMPLETED] ?: false,
            directLaunchMode = prefs[KEY_DIRECT_LAUNCH] ?: false,
            themeMode = prefs[KEY_THEME_MODE] ?: "system"
        )
    }

    suspend fun setSetupCompleted(completed: Boolean) {
        dataStore.edit { it[KEY_SETUP_COMPLETED] = completed }
    }

    suspend fun setDirectLaunchMode(enabled: Boolean) {
        dataStore.edit { it[KEY_DIRECT_LAUNCH] = enabled }
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { it[KEY_THEME_MODE] = mode }
    }

    private companion object {
        val KEY_SETUP_COMPLETED = booleanPreferencesKey("setup_completed")
        val KEY_DIRECT_LAUNCH = booleanPreferencesKey("direct_launch_mode")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
