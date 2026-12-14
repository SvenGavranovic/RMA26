package hr.preschool.game.games.numbers

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import hr.preschool.game.R
import kotlin.random.Random

object NumbersLevels {
    val pieceCounts = listOf(2, 3, 4, 5)

    private val images = listOf(
        R.drawable.number_0,
        R.drawable.number_1,
        R.drawable.number_2,
        R.drawable.number_3,
        R.drawable.number_4,
        R.drawable.number_5,
        R.drawable.number_6,
        R.drawable.number_7,
        R.drawable.number_8,
        R.drawable.number_9,
    )

    private val sounds = listOf(
        R.raw.sound_number_0,
        R.raw.sound_number_1,
        R.raw.sound_number_2,
        R.raw.sound_number_3,
        R.raw.sound_number_4,
        R.raw.sound_number_5,
        R.raw.sound_number_6,
        R.raw.sound_number_7,
        R.raw.sound_number_8,
        R.raw.sound_number_9,
    )

    @DrawableRes
    fun digitImage(digit: Int) = images[digit]

    @RawRes
    fun digitSound(digit: Int) = sounds[digit]

    fun randomDigits(count: Int, random: Random = Random.Default): List<Int> = (0..9).shuffled(random).take(count)
}
