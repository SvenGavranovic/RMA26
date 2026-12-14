package hr.preschool.game.games.puzzle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class PuzzleViewModel(val level: PuzzleLevel) : ViewModel() {

    private val game = PuzzleGame(level.gridSize * level.gridSize)

    var turns by mutableStateOf(game.turns)
        private set

    var solved by mutableStateOf(false)
        private set

    fun onTileClick(index: Int): Boolean {
        if (!game.rotate(index)) return false
        turns = game.turns
        solved = game.isSolved
        return true
    }
}
