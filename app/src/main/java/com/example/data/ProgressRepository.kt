package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dontClickDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dont_click_prefs"
)

data class StoredProgress(
    val clickCount: Int = 0,
    val bestClickCount: Int = 0,
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val legend101Celebrated: Boolean = false
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val CLICK_COUNT = intPreferencesKey("click_count")
        val BEST_CLICK_COUNT = intPreferencesKey("best_click_count")
        val UNLOCKED_ACHIEVEMENTS = stringSetPreferencesKey("unlocked_achievements")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val LEGEND_101_CELEBRATED = booleanPreferencesKey("legend_101_celebrated")
    }

    val progressFlow: Flow<StoredProgress> = context.dontClickDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val unlocked = prefs[Keys.UNLOCKED_ACHIEVEMENTS]
                .orEmpty()
                .mapNotNull { AchievementId.fromKey(it) }
                .toSet()

            StoredProgress(
                clickCount = prefs[Keys.CLICK_COUNT] ?: 0,
                bestClickCount = prefs[Keys.BEST_CLICK_COUNT] ?: 0,
                unlockedAchievements = unlocked,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                legend101Celebrated = prefs[Keys.LEGEND_101_CELEBRATED] ?: false
            )
        }

    suspend fun saveClickState(
        clickCount: Int,
        bestClickCount: Int,
        unlockedAchievements: Set<AchievementId>,
        legend101Celebrated: Boolean
    ) {
        context.dontClickDataStore.edit { prefs ->
            prefs[Keys.CLICK_COUNT] = clickCount
            prefs[Keys.BEST_CLICK_COUNT] = bestClickCount
            prefs[Keys.UNLOCKED_ACHIEVEMENTS] = unlockedAchievements.map { it.key }.toSet()
            prefs[Keys.LEGEND_101_CELEBRATED] = legend101Celebrated
        }
    }

    suspend fun resetClicksOnly() {
        context.dontClickDataStore.edit { prefs ->
            prefs[Keys.CLICK_COUNT] = 0
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dontClickDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dontClickDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }
}
