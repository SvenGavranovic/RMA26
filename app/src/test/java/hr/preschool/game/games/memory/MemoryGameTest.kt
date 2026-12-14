package hr.preschool.game.games.memory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MemoryGameTest {

    private fun MemoryGame.indexesOf(image: Int) = cards.indices.filter { cards[it].image == image }

    @Test
    fun `every picture appears exactly twice`() {
        val game = MemoryGame(listOf(1, 2, 3), Random(1))

        assertEquals(6, game.cards.size)
        game.cards.groupBy { it.image }.values.forEach { assertEquals(2, it.size) }
    }

    @Test
    fun `matching pair stays open and finishes the game`() {
        val game = MemoryGame(listOf(7), Random(1))
        val (first, second) = game.indexesOf(7)

        assertEquals(FlipResult.FIRST_CARD, game.flip(first))
        assertEquals(FlipResult.MATCH, game.flip(second))
        assertTrue(game.isComplete)
    }

    @Test
    fun `mismatch blocks input until the cards are hidden`() {
        val game = MemoryGame(listOf(1, 2), Random(3))
        game.flip(game.indexesOf(1).first())

        assertEquals(FlipResult.MISMATCH, game.flip(game.indexesOf(2).first()))
        assertEquals(FlipResult.IGNORED, game.flip(game.indexesOf(1).last()))

        game.hideMismatched()
        assertTrue(game.cards.none { it.faceUp })
        assertFalse(game.isComplete)
    }

    @Test
    fun `tapping an open card is ignored`() {
        val game = MemoryGame(listOf(1, 2), Random(3))
        game.flip(0)

        assertEquals(FlipResult.IGNORED, game.flip(0))
    }
}
