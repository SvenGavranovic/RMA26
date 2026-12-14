package hr.preschool.game.games.coloring

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.applyCanvas
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Free coloring of one picture: a tap fills the touched area with the selected colour.
 * The areas are found automatically by [RegionMap].
 */
class ColoringViewModel(
    private val resources: Resources,
    @DrawableRes private val pictureRes: Int,
) : ViewModel() {

    var outline by mutableStateOf<ImageBitmap?>(null)
        private set

    var fill by mutableStateOf<ImageBitmap?>(null)
        private set

    /** Changes whenever [fill] is repainted, so the canvas knows when to redraw the mutable bitmap. */
    var fillVersion by mutableIntStateOf(0)
        private set

    var selectedColor by mutableStateOf(ColoringPictures.palette.first())
        private set

    var eraserActive by mutableStateOf(false)
        private set

    var canUndo by mutableStateOf(false)
        private set

    private var picture: LoadedPicture? = null
    private val history = ArrayDeque<PaintStep>()

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.Default) { LoadedPicture.load(resources, pictureRes) }
            picture = loaded
            fill = loaded.fillBitmap.asImageBitmap()
            outline = loaded.outline.asImageBitmap()
        }
    }

    fun selectColor(color: Color) {
        selectedColor = color
        eraserActive = false
    }

    fun selectEraser() {
        eraserActive = true
    }

    fun onTap(x: Int, y: Int): Boolean {
        val loaded = picture ?: return false
        val region = loaded.regions.regionAt(x, y)
        if (!loaded.regions.isFillable(region)) return false

        val newColor = if (eraserActive) WHITE else selectedColor.toArgb()
        val oldColor = loaded.regionColors[region]
        if (oldColor == newColor) return false

        history.addLast(PaintStep(region, oldColor))
        loaded.paint(region, newColor)
        onPictureChanged()
        return true
    }

    fun undo() {
        val loaded = picture ?: return
        val step = history.removeLastOrNull() ?: return
        loaded.paint(step.region, step.previousColor)
        onPictureChanged()
    }

    fun reset() {
        val loaded = picture ?: return
        loaded.clear()
        history.clear()
        onPictureChanged()
    }

    /** The finished picture on white paper with a small margin, ready to be saved. */
    fun renderPicture(): Bitmap? {
        val loaded = picture ?: return null
        val margin = loaded.outline.width / EXPORT_MARGIN_DIVISOR
        val offset = margin.toFloat()
        return createBitmap(loaded.outline.width + 2 * margin, loaded.outline.height + 2 * margin).applyCanvas {
            drawColor(WHITE)
            drawBitmap(loaded.fillBitmap, offset, offset, null)
            drawBitmap(loaded.outline, offset, offset, null)
        }
    }

    private fun onPictureChanged() {
        canUndo = history.isNotEmpty()
        fillVersion++
    }

    private data class PaintStep(val region: Int, val previousColor: Int)

    private class LoadedPicture(
        val outline: Bitmap,
        val regions: RegionMap,
    ) {
        val regionColors = IntArray(regions.regionCount) { WHITE }
        val fillBitmap: Bitmap = createBitmap(outline.width, outline.height)
        private val fillPixels = IntArray(outline.width * outline.height) { i ->
            if (regions.isFillable(regions.labels[i])) WHITE else TRANSPARENT
        }

        init {
            publish()
        }

        fun paint(region: Int, color: Int) {
            regionColors[region] = color
            regions.labels.forEachIndexed { i, label -> if (label == region) fillPixels[i] = color }
            publish()
        }

        fun clear() {
            regionColors.fill(WHITE)
            regions.labels.forEachIndexed { i, label -> if (regions.isFillable(label)) fillPixels[i] = WHITE }
            publish()
        }

        private fun publish() {
            fillBitmap.setPixels(fillPixels, 0, fillBitmap.width, 0, 0, fillBitmap.width, fillBitmap.height)
        }

        companion object {
            fun load(resources: Resources, @DrawableRes pictureRes: Int): LoadedPicture {
                val options = BitmapFactory.Options().apply { inScaled = false }
                val outline = BitmapFactory.decodeResource(resources, pictureRes, options)
                val pixels = IntArray(outline.width * outline.height)
                outline.getPixels(pixels, 0, outline.width, 0, 0, outline.width, outline.height)
                return LoadedPicture(outline, RegionMap(outline.width, outline.height, pixels))
            }
        }
    }

    private companion object {
        val WHITE = Color.White.toArgb()
        const val TRANSPARENT = 0
        const val EXPORT_MARGIN_DIVISOR = 12
    }
}
