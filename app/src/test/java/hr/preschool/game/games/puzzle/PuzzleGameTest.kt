package hr.preschool.game.games.puzzle

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PuzzleGameTest {

    @Test
    fun `puzzle never starts solved`() {
        repeat(200) { seed ->
            assertFalse(PuzzleGame(tileCount = 4, random = Random(seed)).isSolved)
        }
    }

    @Test
    fun `turning every tile upright solves the puzzle`() {
        val game = PuzzleGame(tileCount = 9, random = Random(42))

        game.turns.forEachIndexed { index, turns ->
            repeat((4 - turns % 4) % 4) { game.rotate(index) }
        }

        assertTrue(game.isSolved)
        assertFalse(game.rotate(0))
    }
}
