package hr.preschool.game.games.numbers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NumbersViewModelTest {

    @Test
    fun `pieces are the same digits as the shadows`() {
        val viewModel = NumbersViewModel(pieceCount = 5)

        assertEquals(5, viewModel.shadows.toSet().size)
        assertEquals(viewModel.shadows.toSet(), viewModel.pieces.toSet())
    }

    @Test
    fun `digit is only accepted on its own shadow`() {
        val viewModel = NumbersViewModel(pieceCount = 2)
        val (first, second) = viewModel.shadows

        assertFalse(viewModel.tryPlace(first, second))
        assertFalse(viewModel.tryPlace(first, null))
        assertTrue(viewModel.tryPlace(first, first))
        assertFalse(viewModel.completed)

        assertTrue(viewModel.tryPlace(second, second))
        assertTrue(viewModel.completed)
    }
}
