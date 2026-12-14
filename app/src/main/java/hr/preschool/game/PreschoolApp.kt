package hr.preschool.game

import android.app.Application
import hr.preschool.game.audio.SoundManager
import hr.preschool.game.data.SettingsRepository
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Owns the app-wide singletons and keeps the audio engine in sync with the saved settings. */
class PreschoolApp : Application() {

    val settingsRepository by lazy { SettingsRepository(this) }
    val soundManager by lazy { SoundManager(this) }

    private val appScope = MainScope()

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            settingsRepository.settings.collect { settings ->
                soundManager.setSoundsEnabled(settings.soundsEnabled)
                soundManager.setMusicEnabled(settings.musicEnabled)
            }
        }
    }
}
