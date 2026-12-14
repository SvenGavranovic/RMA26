package hr.preschool.game.games

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import hr.preschool.game.R
import hr.preschool.game.games.alphabet.Letters
import hr.preschool.game.games.coloring.ColoringPictures
import hr.preschool.game.games.memory.MemoryLevel
import hr.preschool.game.games.numbers.NumbersLevels
import hr.preschool.game.games.puzzle.PuzzleLevel
import hr.preschool.game.games.sequence.SequenceLevel
import hr.preschool.game.ui.theme.GameColors

enum class Game(
    @StringRes val title: Int,
    @DrawableRes val icon: Int,
    val color: Color,
) {
    COLORING(R.string.game_coloring, R.drawable.coloring_car, GameColors.Pink),
    SEQUENCE(R.string.game_sequence, R.drawable.seq_cat, GameColors.Green),
    NUMBERS(R.string.game_numbers, R.drawable.number_3, GameColors.Blue),
    ALPHABET(R.string.game_alphabet, R.drawable.letter_a, GameColors.Red),
    MEMORY(R.string.game_memory, R.drawable.menu_memory, GameColors.Purple),
    PUZZLE(R.string.game_puzzle, R.drawable.menu_puzzle, GameColors.Orange),
    ;

    val levels: List<LevelPreview> by lazy {
        when (this) {
            COLORING -> ColoringPictures.all.map { LevelPreview.Picture(it) }
            SEQUENCE -> SequenceLevel.all.map { LevelPreview.Picture(it.items.first()) }
            NUMBERS -> NumbersLevels.pieceCounts.map { LevelPreview.Picture(NumbersLevels.digitImage(it)) }
            ALPHABET -> Letters.all.map { LevelPreview.Picture(it.image) }
            MEMORY -> MemoryLevel.all.map { LevelPreview.Grid(it.columns, it.rows) }
            PUZZLE -> PuzzleLevel.all.map { LevelPreview.Picture(it.image) }
        }
    }
}

sealed interface LevelPreview {
    data class Picture(@DrawableRes val image: Int) : LevelPreview
    data class Grid(val columns: Int, val rows: Int) : LevelPreview
}
