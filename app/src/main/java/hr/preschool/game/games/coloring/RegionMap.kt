package hr.preschool.game.games.coloring

/**
 * Labels the enclosed areas of an outline drawing so a tap maps directly to a region.
 * Areas touching the image border are background and can't be coloured.
 *
 * @param pixels ARGB pixels of the outline image: opaque lines on a transparent background.
 */
class RegionMap(val width: Int, val height: Int, pixels: IntArray) {

    /** Region id of every pixel, or a negative value ([LINE], [BACKGROUND]) for pixels that can't be coloured. */
    val labels = IntArray(width * height) { LINE }

    var regionCount = 0
        private set

    init {
        require(pixels.size == width * height) { "pixel count does not match size" }
        labelRegions(pixels)
        markBackground()
        growIntoLineEdges(pixels)
    }

    fun regionAt(x: Int, y: Int): Int = if (x in 0 until width && y in 0 until height) labels[y * width + x] else BACKGROUND

    fun isFillable(region: Int) = region >= 0

    private fun labelRegions(pixels: IntArray) {
        val queue = IntArray(width * height)
        for (start in labels.indices) {
            if (labels[start] != LINE || isLine(pixels[start])) continue
            val region = regionCount++
            var head = 0
            var tail = 0
            labels[start] = region
            queue[tail++] = start
            while (head < tail) {
                forEachNeighbour(queue[head++]) { neighbour ->
                    if (labels[neighbour] == LINE && !isLine(pixels[neighbour])) {
                        labels[neighbour] = region
                        queue[tail++] = neighbour
                    }
                }
            }
        }
    }

    private fun markBackground() {
        val touchesBorder = BooleanArray(regionCount)
        forEachBorderPixel { p -> if (isFillable(labels[p])) touchesBorder[labels[p]] = true }
        for (p in labels.indices) {
            if (isFillable(labels[p]) && touchesBorder[labels[p]]) labels[p] = BACKGROUND
        }
    }

    /**
     * Gives the semi-transparent, anti-aliased edge pixels of the lines to a neighbouring region,
     * so the colour reaches under the line without a white halo.
     */
    private fun growIntoLineEdges(pixels: IntArray) {
        repeat(EDGE_GROW_PASSES) {
            val snapshot = labels.copyOf()
            for (p in labels.indices) {
                if (snapshot[p] != LINE || alpha(pixels[p]) >= SOLID_ALPHA) continue
                forEachNeighbour(p) { neighbour ->
                    if (labels[p] == LINE && isFillable(snapshot[neighbour])) labels[p] = snapshot[neighbour]
                }
            }
        }
    }

    private inline fun forEachNeighbour(p: Int, action: (Int) -> Unit) {
        val x = p % width
        val y = p / width
        if (x > 0) action(p - 1)
        if (x < width - 1) action(p + 1)
        if (y > 0) action(p - width)
        if (y < height - 1) action(p + width)
    }

    private inline fun forEachBorderPixel(action: (Int) -> Unit) {
        for (x in 0 until width) {
            action(x)
            action((height - 1) * width + x)
        }
        for (y in 0 until height) {
            action(y * width)
            action(y * width + width - 1)
        }
    }

    companion object {
        const val LINE = -1
        const val BACKGROUND = -2

        private const val LINE_ALPHA = 128
        private const val SOLID_ALPHA = 250
        private const val EDGE_GROW_PASSES = 3

        private fun alpha(argb: Int) = argb ushr 24

        private fun isLine(argb: Int) = alpha(argb) >= LINE_ALPHA
    }
}
