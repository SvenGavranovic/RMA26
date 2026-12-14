package hr.preschool.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import hr.preschool.game.games.Game
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class Settings(
    val musicEnabled: Boolean = true,
    val soundsEnabled: Boolean = true,
    val completedLevels: Set<String> = emptySet(),
) {
    fun isCompleted(game: Game, level: Int) = SettingsRepository.levelKey(game, level) in completedLevels
}

/** Persists the settings and finished levels. The app language is stored by AppCompat. */
class SettingsRepository(private val context: Context) {

    val settings: Flow<Settings> = context.dataStore.data.map { prefs ->
        Settings(
            musicEnabled = prefs[MUSIC_ENABLED] ?: true,
            soundsEnabled = prefs[SOUNDS_ENABLED] ?: true,
            completedLevels = prefs[COMPLETED_LEVELS].orEmpty(),
        )
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[MUSIC_ENABLED] = enabled }
    }

    suspend fun setSoundsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[SOUNDS_ENABLED] = enabled }
    }

    suspend fun markLevelCompleted(game: Game, level: Int) {
        context.dataStore.edit { prefs ->
            prefs[COMPLETED_LEVELS] = prefs[COMPLETED_LEVELS].orEmpty() + levelKey(game, level)
        }
    }

    companion object {
        private val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        private val SOUNDS_ENABLED = booleanPreferencesKey("sounds_enabled")
        private val COMPLETED_LEVELS = stringSetPreferencesKey("completed_levels")

        fun levelKey(game: Game, level: Int) = "${game.name}:$level"
    }
}
