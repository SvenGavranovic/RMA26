package hr.preschool.game.games.memory

import androidx.annotation.DrawableRes
import kotlin.random.Random

data class MemoryCard(
    val id: Int,
    @DrawableRes val image: Int,
    val faceUp: Boolean = false,
    val matched: Boolean = false,
)

enum class FlipResult { IGNORED, FIRST_CARD, MATCH, MISMATCH }

/** Memory game rules, free of Android dependencies. */
class MemoryGame(images: List<Int>, random: Random = Random.Default) {

    var cards: List<MemoryCard> = (images + images)
        .shuffled(random)
        .mapIndexed { index, image -> MemoryCard(id = index, image = image) }
        private set

    var waitingForHide = false
        private set

    val isComplete get() = cards.all { it.matched }

    private var firstIndex: Int? = null

    fun flip(index: Int): FlipResult {
        val card = cards[index]
        if (waitingForHide || card.faceUp || card.matched) return FlipResult.IGNORED

        cards = cards.mapIndexed { i, c -> if (i == index) c.copy(faceUp = true) else c }

        val first = firstIndex
        if (first == null) {
            firstIndex = index
            return FlipResult.FIRST_CARD
        }
        firstIndex = null

        if (cards[first].image != card.image) {
            waitingForHide = true
            return FlipResult.MISMATCH
        }
        cards = cards.mapIndexed { i, c -> if (i == first || i == index) c.copy(matched = true) else c }
        return FlipResult.MATCH
    }

    fun hideMismatched() {
        cards = cards.map { if (it.faceUp && !it.matched) it.copy(faceUp = false) else it }
        waitingForHide = false
    }
}
