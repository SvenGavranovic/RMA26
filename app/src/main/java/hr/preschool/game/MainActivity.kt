package hr.preschool.game

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import hr.preschool.game.audio.LocalSoundManager
import hr.preschool.game.navigation.AppNavigation
import hr.preschool.game.ui.theme.PreschoolTheme

/** Extends [AppCompatActivity] so the per-app language also works on Android 12 and older. */
class MainActivity : AppCompatActivity() {

    private val app get() = application as PreschoolApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        setContent {
            PreschoolTheme {
                CompositionLocalProvider(LocalSoundManager provides app.soundManager) {
                    AppNavigation()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        app.soundManager.onAppForeground()
    }

    override fun onStop() {
        app.soundManager.onAppBackground()
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}
