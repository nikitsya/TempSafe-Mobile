package com.example.dustlab.data.local

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(
    name = "theme_preferences",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, "tempsafe_preferences", setOf("dark_theme")))
    }
)

class ThemePreferences(context: Context) {
    private val dataStore = context.applicationContext.themeDataStore
    private val darkThemeKey = booleanPreferencesKey("dark_theme")

    val darkTheme = dataStore.data
        .catch { error ->
            if (error is IOException) {
                Log.e("ThemePreferences", "Could not read theme preference", error)
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences -> preferences[darkThemeKey] ?: false }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[darkThemeKey] = enabled }
    }
}
