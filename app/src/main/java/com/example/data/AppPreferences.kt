package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.classQuestDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "p61_class_quest_prefs",
)

data class PersistedProgress(
    val selectedCharacterId: Int = 1,
    val highScore: Int = 0,
    val totalGamesPlayed: Int = 0,
    val exploredHotspotIds: Set<String> = emptySet(),
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val SELECTED_CHARACTER_ID = intPreferencesKey("selected_character_id")
        val HIGH_SCORE = intPreferencesKey("high_score")
        val TOTAL_GAMES_PLAYED = intPreferencesKey("total_games_played")
        val EXPLORED_HOTSPOTS = stringSetPreferencesKey("explored_hotspots")
    }

    val progressFlow: Flow<PersistedProgress> = context.classQuestDataStore.data.map { prefs ->
        PersistedProgress(
            selectedCharacterId = prefs[Keys.SELECTED_CHARACTER_ID] ?: 1,
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            totalGamesPlayed = prefs[Keys.TOTAL_GAMES_PLAYED] ?: 0,
            exploredHotspotIds = prefs[Keys.EXPLORED_HOTSPOTS] ?: emptySet(),
        )
    }

    suspend fun saveSelectedCharacter(characterId: Int) {
        context.classQuestDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CHARACTER_ID] = characterId
        }
    }

    suspend fun markHotspotExplored(hotspotId: String) {
        context.classQuestDataStore.edit { prefs ->
            val current = prefs[Keys.EXPLORED_HOTSPOTS] ?: emptySet()
            prefs[Keys.EXPLORED_HOTSPOTS] = current + hotspotId
        }
    }

    suspend fun recordQuizScore(score: Int) {
        context.classQuestDataStore.edit { prefs ->
            val currentBest = prefs[Keys.HIGH_SCORE] ?: 0
            if (score > currentBest) {
                prefs[Keys.HIGH_SCORE] = score
            }
            val played = prefs[Keys.TOTAL_GAMES_PLAYED] ?: 0
            prefs[Keys.TOTAL_GAMES_PLAYED] = played + 1
        }
    }
}
