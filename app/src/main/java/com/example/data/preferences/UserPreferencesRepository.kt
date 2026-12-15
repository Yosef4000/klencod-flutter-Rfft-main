package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rafiq_preferences")

enum class ThemeMode(val arabicLabel: String) {
    SYSTEM("تلقائي (النظام)"),
    LIGHT("الوضع النهاري"),
    DARK("الوضع الليلي")
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val LOGGED_IN_ADMIN = stringPreferencesKey("logged_in_admin")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val studentName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.STUDENT_NAME].orEmpty()
    }

    val loggedInAdmin: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_ADMIN]?.takeIf { it.isNotBlank() }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setStudentName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = name.trim()
        }
    }

    suspend fun setLoggedInAdmin(username: String?) {
        context.dataStore.edit { prefs ->
            if (username.isNullOrBlank()) {
                prefs.remove(Keys.LOGGED_IN_ADMIN)
            } else {
                prefs[Keys.LOGGED_IN_ADMIN] = username
            }
        }
    }
}
