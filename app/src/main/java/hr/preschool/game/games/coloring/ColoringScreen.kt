package hr.preschool.game.games.coloring

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.preschool.game.R
import hr.preschool.game.audio.LocalSoundManager
import hr.preschool.game.ui.components.GameScaffold
import hr.preschool.game.ui.components.RoundImageButton
import hr.preschool.game.ui.components.bouncyClickable
import hr.preschool.game.ui.theme.GameColors
import kotlin.math.min
import kotlin.math.roundToInt

private const val PICTURE_FILL_RATIO = 0.94f
private const val SELECTED_COLOR_SCALE = 1.2f

@Composable
fun ColoringScreen(levelIndex: Int, stateKey: String, onBack: () -> Unit) {
    val resources = LocalContext.current.resources
    val viewModel: ColoringViewModel = viewModel(key = stateKey) {
        ColoringViewModel(resources, ColoringPictures.all[levelIndex])
    }
    val sound = LocalSoundManager.current

    GameScaffold(
        onBack = onBack,
        backgroundColor = GameColors.Cream,
        sideContent = { ColoringTools(viewModel) },
    ) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .shadow(8.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            val outline = viewModel.outline
            val fill = viewModel.fill
            if (outline == null || fill == null) {
                CircularProgressIndicator(color = GameColors.Pink)
            } else {
                ColoringCanvas(outline, fill, fillVersion = { viewModel.fillVersion }) { x, y ->
                    if (viewModel.onTap(x, y)) sound.playEffect(R.raw.sound_pickup)
                }
                SaveToGalleryButton(
                    renderPicture = viewModel::renderPicture,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                )
            }
        }
        Palette(
            selected = viewModel.selectedColor.takeUnless { viewModel.eraserActive },
            onSelect = viewModel::selectColor,
        )
    }
}

@Composable
private fun ColoringTools(viewModel: ColoringViewModel) {
    Column(
        Modifier
            .fillMaxHeight()
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RoundImageButton(
            image = R.drawable.icon_undo,
            contentDescription = stringResource(R.string.action_undo),
            onClick = viewModel::undo,
            enabled = viewModel.canUndo,
        )
        RoundImageButton(
            image = R.drawable.icon_reset,
            contentDescription = stringResource(R.string.action_reset),
            onClick = viewModel::reset,
        )
        RoundImageButton(
            image = R.drawable.icon_eraser,
            contentDescription = stringResource(R.string.action_eraser),
            onClick = viewModel::selectEraser,
            selected = viewModel.eraserActive,
        )
    }
}

/** Draws the colours with the outline on top, fitted to the available space; taps are reported in image pixels. */
@Composable
private fun ColoringCanvas(
    outline: ImageBitmap,
    fill: ImageBitmap,
    fillVersion: () -> Int,
    onTapPixel: (x: Int, y: Int) -> Unit,
) {
    fun fit(width: Float, height: Float): Pair<Float, Offset> {
        val scale = min(width / outline.width, height / outline.height) * PICTURE_FILL_RATIO
        val offset = Offset((width - outline.width * scale) / 2, (height - outline.height * scale) / 2)
        return scale to offset
    }

    Canvas(
        Modifier
            .fillMaxSize()
            .pointerInput(outline) {
                detectTapGestures { position ->
                    val (scale, offset) = fit(size.width.toFloat(), size.height.toFloat())
                    onTapPixel(
                        ((position.x - offset.x) / scale).roundToInt(),
                        ((position.y - offset.y) / scale).roundToInt(),
                    )
                }
            },
    ) {
        fillVersion()
        val (scale, offset) = fit(size.width, size.height)
        val dstOffset = IntOffset(offset.x.roundToInt(), offset.y.roundToInt())
        val dstSize = IntSize((outline.width * scale).roundToInt(), (outline.height * scale).roundToInt())
        drawImage(fill, dstOffset = dstOffset, dstSize = dstSize)
        drawImage(outline, dstOffset = dstOffset, dstSize = dstSize)
    }
}

@Composable
private fun Palette(selected: Color?, onSelect: (Color) -> Unit) {
    val colors = ColoringPictures.palette
    Row(
        Modifier
            .fillMaxHeight()
            .padding(start = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        colors.chunked(colors.size / 2).forEach { column ->
            Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceEvenly) {
                column.forEach { color ->
                    PaletteColor(color, selected = color == selected) { onSelect(color) }
                }
            }
        }
    }
}

@Composable
private fun PaletteColor(color: Color, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) SELECTED_COLOR_SCALE else 1f, label = "colorScale")
    Box(
        Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(if (selected) 8.dp else 3.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .border(if (selected) 5.dp else 2.dp, Color.White, CircleShape)
            .bouncyClickable(onClick = onClick),
    )
}
