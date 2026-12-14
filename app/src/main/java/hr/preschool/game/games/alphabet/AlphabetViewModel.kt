package hr.preschool.game.games.alphabet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class AlphabetViewModel(val letter: Letter) : ViewModel() {

    var placed by mutableStateOf(false)
        private set

    fun tryPlace(onShadow: Boolean): Boolean {
        if (onShadow) placed = true
        return onShadow
    }
}
