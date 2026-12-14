package hr.preschool.game.games.sequence

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SequenceTest {

    @Test
    fun `every level offers its answer`() {
        SequenceLevel.all.forEach { level -> assertTrue(level.answer in level.options) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `level without the answer among the options is rejected`() {
        SequenceLevel(items = listOf(1, 2, 1), missingIndex = 2, options = listOf(2, 3))
    }

    @Test
    fun `only the correct option solves the level`() {
        val level = SequenceLevel(items = listOf(1, 2, 1, 2), missingIndex = 3, options = listOf(1, 2, 3))
        val viewModel = SequenceViewModel(level)

        assertFalse(viewModel.tryAnswer(1))
        assertFalse(viewModel.solved)
        assertTrue(viewModel.tryAnswer(2))
        assertTrue(viewModel.solved)
    }
}
