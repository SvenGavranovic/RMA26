package hr.preschool.game.games.puzzle

import kotlin.random.Random

/**
 * Rotation puzzle: every tile starts turned by a random multiple of 90° and each tap turns it
 * by another 90°. [turns] holds the total quarter turns per tile and is never wrapped, so the
 * UI can always animate clockwise; a tile is upright when its count is divisible by four.
 */
class PuzzleGame(tileCount: Int, random: Random = Random.Default) {

    var turns: List<Int> = randomStart(tileCount, random)
        private set

    val isSolved get() = turns.all { it % QUARTERS == 0 }

    fun rotate(index: Int): Boolean {
        if (isSolved) return false
        turns = turns.mapIndexed { i, t -> if (i == index) t + 1 else t }
        return true
    }

    private companion object {
        const val QUARTERS = 4

        fun randomStart(tileCount: Int, random: Random): List<Int> {
            val start = MutableList(tileCount) { random.nextInt(QUARTERS) }
            if (start.all { it == 0 }) start[random.nextInt(tileCount)] = 1 + random.nextInt(QUARTERS - 1)
            return start
        }
    }
}
