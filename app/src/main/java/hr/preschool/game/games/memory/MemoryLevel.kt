package hr.preschool.game.games.memory

import hr.preschool.game.R

data class MemoryLevel(val columns: Int, val rows: Int) {
    val pairs get() = columns * rows / 2

    companion object {
        val all = listOf(
            MemoryLevel(columns = 2, rows = 2),
            MemoryLevel(columns = 3, rows = 2),
            MemoryLevel(columns = 4, rows = 2),
            MemoryLevel(columns = 4, rows = 3),
        )

        val images = listOf(
            R.drawable.memory_apple,
            R.drawable.memory_banana,
            R.drawable.memory_barn,
            R.drawable.memory_bird,
            R.drawable.memory_cat,
            R.drawable.memory_dog,
            R.drawable.memory_fish,
            R.drawable.memory_grapes,
            R.drawable.memory_house,
            R.drawable.memory_peach,
            R.drawable.memory_pear,
            R.drawable.memory_plum,
            R.drawable.memory_station,
        )
    }
}
