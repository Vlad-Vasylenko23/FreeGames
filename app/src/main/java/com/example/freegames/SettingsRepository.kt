package com.example.freegames

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "free_games_settings"
)

object PlatformOption {
    const val ALL = "all"
    const val PC = "pc"
    const val BROWSER = "browser"

    fun label(value: String): String = when (value) {
        PC -> "Лише PC (Windows)"
        BROWSER -> "Лише Web Browser"
        else -> "Усі платформи"
    }
}

class SettingsRepository(private val context: Context) {

    private val defaultPlatformKey = stringPreferencesKey("default_platform")
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_game_ids")

    val defaultPlatformFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[defaultPlatformKey] ?: PlatformOption.ALL
    }

    val favoriteIdsFlow: Flow<Set<Int>> = context.dataStore.data.map { preferences ->
        preferences[favoriteIdsKey]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun saveDefaultPlatform(platform: String) {
        context.dataStore.edit { preferences ->
            preferences[defaultPlatformKey] = platform
        }
    }

    suspend fun toggleFavorite(gameId: Int) {
        context.dataStore.edit { preferences ->
            val current = preferences[favoriteIdsKey]?.toMutableSet() ?: mutableSetOf()
            val idStr = gameId.toString()
            if (current.contains(idStr)) {
                current.remove(idStr)
            } else {
                current.add(idStr)
            }
            preferences[favoriteIdsKey] = current
        }
    }
}