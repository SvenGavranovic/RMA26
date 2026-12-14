package hr.preschool.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import androidx.compose.runtime.staticCompositionLocalOf
import hr.preschool.game.R

/**
 * Plays the looping background music, short effects through [SoundPool] and spoken
 * letters and numbers through [MediaPlayer], one clip at a time.
 *
 * Music stays off until the saved settings arrive, so it never starts when it is disabled.
 */
class SoundManager(private val context: Context) {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(MAX_EFFECT_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val effectIds = mutableMapOf<Int, Int>()

    private var music: MediaPlayer? = null
    private var voice: MediaPlayer? = null

    private var musicEnabled = false
    private var soundsEnabled = true
    private var inForeground = false

    init {
        preload(R.raw.sound_pickup, R.raw.sound_drop)
    }

    fun preload(@RawRes vararg resIds: Int) {
        resIds.forEach { id -> effectIds.getOrPut(id) { soundPool.load(context, id, 1) } }
    }

    fun playEffect(@RawRes resId: Int) {
        if (!soundsEnabled) return
        val soundId = effectIds[resId]
        if (soundId == null) {
            preload(resId)
            return
        }
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    fun playVoice(@RawRes resId: Int) {
        if (!soundsEnabled) return
        stopVoice()
        voice = MediaPlayer.create(context, resId)?.apply {
            setOnCompletionListener { player ->
                player.release()
                if (voice === player) voice = null
            }
            start()
        }
    }

    fun setSoundsEnabled(enabled: Boolean) {
        soundsEnabled = enabled
        if (!enabled) stopVoice()
    }

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        updateMusic()
    }

    fun onAppForeground() {
        inForeground = true
        updateMusic()
    }

    fun onAppBackground() {
        inForeground = false
        updateMusic()
        stopVoice()
    }

    private fun stopVoice() {
        voice?.release()
        voice = null
    }

    private fun updateMusic() {
        if (musicEnabled && inForeground) {
            val player = music ?: createMusicPlayer()?.also { music = it }
            if (player != null && !player.isPlaying) player.start()
        } else {
            music?.takeIf { it.isPlaying }?.pause()
        }
    }

    private fun createMusicPlayer() = MediaPlayer.create(context, R.raw.music_background)?.apply {
        isLooping = true
        setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
    }

    private companion object {
        const val MAX_EFFECT_STREAMS = 4
        const val MUSIC_VOLUME = 0.35f
    }
}

val LocalSoundManager = staticCompositionLocalOf<SoundManager> {
    error("SoundManager is not provided")
}
