package hr.preschool.game.games.coloring

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RegionMapTest {

    private val side = 7
    private val black = 0xFF000000.toInt()
    private val antiAliasedBlack = 0xB0000000.toInt()

    /** A square outline with an empty inside, surrounded by a transparent border. */
    private fun squarePicture() = IntArray(side * side) { i ->
        val x = i % side
        val y = i / side
        val onOutline = (x == 1 || x == 5) && y in 1..5 || (y == 1 || y == 5) && x in 1..5
        if (onOutline) black else 0
    }

    @Test
    fun `inside of a closed outline is one fillable region`() {
        val map = RegionMap(side, side, squarePicture())

        assertTrue(map.isFillable(map.regionAt(3, 3)))
        assertEquals(map.regionAt(2, 2), map.regionAt(4, 4))
    }

    @Test
    fun `background around the drawing can not be coloured`() {
        val map = RegionMap(side, side, squarePicture())

        assertEquals(RegionMap.BACKGROUND, map.regionAt(0, 0))
        assertEquals(RegionMap.BACKGROUND, map.regionAt(6, 3))
    }

    @Test
    fun `outline pixels and taps outside the picture are not fillable`() {
        val map = RegionMap(side, side, squarePicture())

        assertEquals(RegionMap.LINE, map.regionAt(1, 3))
        assertFalse(map.isFillable(map.regionAt(-1, 3)))
        assertFalse(map.isFillable(map.regionAt(3, 99)))
    }

    @Test
    fun `semi transparent outline edges join a neighbouring region`() {
        val pixels = squarePicture().apply { this[3 * side + 1] = antiAliasedBlack }
        val map = RegionMap(side, side, pixels)

        assertNotEquals(RegionMap.LINE, map.regionAt(1, 3))
    }
}
