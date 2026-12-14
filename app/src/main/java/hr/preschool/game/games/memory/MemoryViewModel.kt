package hr.preschool.game.games.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MemoryViewModel(val level: MemoryLevel) : ViewModel() {

    private val game = MemoryGame(MemoryLevel.images.shuffled().take(level.pairs))

    private val _cards = MutableStateFlow(game.cards)
    val cards: StateFlow<List<MemoryCard>> = _cards.asStateFlow()

    private val _completed = MutableStateFlow(false)
    val completed: StateFlow<Boolean> = _completed.asStateFlow()

    fun onCardClick(index: Int): FlipResult {
        val result = game.flip(index)
        _cards.value = game.cards
        when (result) {
            FlipResult.MISMATCH -> hideMismatchedLater()
            FlipResult.MATCH -> if (game.isComplete) completeLater()
            FlipResult.FIRST_CARD, FlipResult.IGNORED -> Unit
        }
        return result
    }

    private fun hideMismatchedLater() = viewModelScope.launch {
        delay(HIDE_DELAY_MS)
        game.hideMismatched()
        _cards.value = game.cards
    }

    private fun completeLater() = viewModelScope.launch {
        delay(COMPLETE_DELAY_MS)
        _completed.value = true
    }

    private companion object {
        const val HIDE_DELAY_MS = 1_000L
        const val COMPLETE_DELAY_MS = 600L
    }
}
