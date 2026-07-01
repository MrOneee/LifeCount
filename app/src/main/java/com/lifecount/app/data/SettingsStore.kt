package com.lifecount.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lifecount.app.state.GameSettings
import com.lifecount.app.state.GameState
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.lifeCountDataStore by preferencesDataStore(name = "life_count")

private val gameStateJson = Json {
    ignoreUnknownKeys = true
}

fun encodeGameState(state: GameState): String {
    return gameStateJson.encodeToString(state)
}

fun decodeGameState(value: String): GameState? {
    return runCatching {
        gameStateJson.decodeFromString<GameState>(value)
    }.getOrNull()
}

class SettingsStore(
    private val context: Context,
) {
    suspend fun loadSettings(): GameSettings {
        val preferences = context.lifeCountDataStore.data.first()
        return GameSettings(
            playerCount = preferences[PlayerCountKey] ?: 2,
            startingLife = preferences[StartingLifeKey] ?: 20,
            commanderModeEnabled = preferences[CommanderModeKey] ?: false,
            commanderDamageLimit = preferences[CommanderLimitKey] ?: 21,
        )
    }

    suspend fun saveSettings(settings: GameSettings) {
        context.lifeCountDataStore.edit { preferences ->
            preferences[PlayerCountKey] = settings.playerCount
            preferences[StartingLifeKey] = settings.startingLife
            preferences[CommanderModeKey] = settings.commanderModeEnabled
            preferences[CommanderLimitKey] = settings.commanderDamageLimit
        }
    }

    suspend fun loadGameState(): GameState? {
        val preferences = context.lifeCountDataStore.data.first()
        return preferences[CurrentGameKey]?.let(::decodeGameState)
    }

    suspend fun saveGameState(state: GameState) {
        context.lifeCountDataStore.edit { preferences ->
            preferences[CurrentGameKey] = encodeGameState(state)
        }
    }

    suspend fun clearGameState() {
        context.lifeCountDataStore.edit { preferences ->
            preferences.remove(CurrentGameKey)
        }
    }

    private companion object {
        val PlayerCountKey = intPreferencesKey("player_count")
        val StartingLifeKey = intPreferencesKey("starting_life")
        val CommanderModeKey = booleanPreferencesKey("commander_mode_enabled")
        val CommanderLimitKey = intPreferencesKey("commander_damage_limit")
        val CurrentGameKey = stringPreferencesKey("current_game")
    }
}
