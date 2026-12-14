package hr.preschool.game.games.puzzle

import androidx.annotation.DrawableRes
import hr.preschool.game.R

data class PuzzleLevel(@DrawableRes val image: Int, val gridSize: Int) {
    companion object {
        val all = listOf(
            PuzzleLevel(R.drawable.puzzle_spring, gridSize = 2),
            PuzzleLevel(R.drawable.puzzle_summer, gridSize = 2),
            PuzzleLevel(R.drawable.puzzle_autumn, gridSize = 3),
            PuzzleLevel(R.drawable.puzzle_winter, gridSize = 3),
        )
    }
}
