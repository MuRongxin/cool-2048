package com.cool2048.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "cool2048")

data class AppSettings(
    val themeId: String = "neon",
    val soundOn: Boolean = true,
    val hapticsOn: Boolean = true,
    val gridSize: Int = 4,
    val mode: String = "CLASSIC"
)

class GameRepository(private val context: Context) {

    suspend fun loadBest(mode: String, size: Int): Int =
        context.dataStore.data.first()[intPreferencesKey("best_${mode}_$size")] ?: 0

    suspend fun saveBest(mode: String, size: Int, score: Int) {
        context.dataStore.edit { it[intPreferencesKey("best_${mode}_$size")] = score }
    }

    suspend fun loadSettings(): AppSettings {
        val p = context.dataStore.data.first()
        return AppSettings(
            themeId = p[stringPreferencesKey("theme_id")] ?: "neon",
            soundOn = p[booleanPreferencesKey("sound_on")] ?: true,
            hapticsOn = p[booleanPreferencesKey("haptics_on")] ?: true,
            gridSize = p[intPreferencesKey("grid_size")] ?: 4,
            mode = p[stringPreferencesKey("mode")] ?: "CLASSIC"
        )
    }

    suspend fun saveSettings(s: AppSettings) {
        context.dataStore.edit {
            it[stringPreferencesKey("theme_id")] = s.themeId
            it[booleanPreferencesKey("sound_on")] = s.soundOn
            it[booleanPreferencesKey("haptics_on")] = s.hapticsOn
            it[intPreferencesKey("grid_size")] = s.gridSize
            it[stringPreferencesKey("mode")] = s.mode
        }
    }

    suspend fun saveGame(mode: String, size: Int, encoded: String) {
        context.dataStore.edit { it[stringPreferencesKey("save_${mode}_$size")] = encoded }
    }

    suspend fun loadSavedGame(mode: String, size: Int): String? =
        context.dataStore.data.first()[stringPreferencesKey("save_${mode}_$size")]

    suspend fun loadAchievements(): Set<String> =
        context.dataStore.data.first()[stringSetPreferencesKey("achievements")] ?: emptySet()

    suspend fun saveAchievements(ids: Set<String>) {
        context.dataStore.edit { it[stringSetPreferencesKey("achievements")] = ids }
    }
}
