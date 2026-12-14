package hr.preschool.game.games.sequence

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class SequenceViewModel(val level: SequenceLevel) : ViewModel() {

    val options: List<Int> = level.options.shuffled()

    var solved by mutableStateOf(false)
        private set

    fun tryAnswer(option: Int): Boolean {
        if (option != level.answer) return false
        solved = true
        return true
    }
}
