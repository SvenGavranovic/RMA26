package hr.preschool.game.games.sequence

import androidx.annotation.DrawableRes
import hr.preschool.game.R

/** [items] is the whole sequence; the item at [missingIndex] is hidden and must be found among [options]. */
data class SequenceLevel(
    val items: List<Int>,
    val missingIndex: Int,
    val options: List<Int>,
) {
    @get:DrawableRes
    val answer: Int get() = items[missingIndex]

    init {
        require(missingIndex in items.indices) { "missingIndex out of range" }
        require(answer in options) { "options must contain the answer" }
    }

    companion object {
        private val square = R.drawable.shape_square
        private val triangle = R.drawable.shape_triangle
        private val circle = R.drawable.shape_circle
        private val cat = R.drawable.seq_cat
        private val dog = R.drawable.seq_dog
        private val right = R.drawable.arrow_right
        private val left = R.drawable.arrow_left
        private val frogSitting = R.drawable.frog_3
        private val frogTakingOff = R.drawable.frog_0
        private val frogFlying = R.drawable.frog_1
        private val frogLanding = R.drawable.frog_2
        private val frogEating = R.drawable.frog_4

        val all = listOf(
            SequenceLevel(
                items = listOf(square, triangle, square, triangle, square),
                missingIndex = 4,
                options = listOf(circle, triangle, square),
            ),
            SequenceLevel(
                items = listOf(cat, dog, dog, cat, dog, dog),
                missingIndex = 4,
                options = listOf(dog, cat, R.drawable.seq_pig, R.drawable.seq_cow),
            ),
            SequenceLevel(
                items = listOf(right, left, left, right, left, left),
                missingIndex = 5,
                options = listOf(right, left),
            ),
            SequenceLevel(
                items = listOf(frogSitting, frogTakingOff, frogFlying, frogLanding, frogEating),
                missingIndex = 4,
                options = listOf(frogTakingOff, frogFlying, frogLanding, frogSitting, frogEating),
            ),
        )
    }
}
