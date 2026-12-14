package hr.preschool.game.games.numbers

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class NumbersViewModel(pieceCount: Int) : ViewModel() {

    val shadows: List<Int> = NumbersLevels.randomDigits(pieceCount)
    val pieces: List<Int> = shadows.shuffled()

    var placed by mutableStateOf(emptySet<Int>())
        private set

    val completed get() = placed.size == shadows.size

    fun tryPlace(digit: Int, shadowDigit: Int?): Boolean {
        if (digit != shadowDigit) return false
        placed = placed + digit
        return true
    }
}
