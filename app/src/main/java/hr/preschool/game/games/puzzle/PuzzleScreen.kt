package hr.preschool.game.games.puzzle

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.preschool.game.R
import hr.preschool.game.audio.LocalSoundManager
import hr.preschool.game.ui.components.bouncyClickable
import kotlinx.coroutines.delay

private const val SOLVED_DELAY_MS = 900L

@Composable
fun PuzzleScreen(levelIndex: Int, stateKey: String, onSolved: () -> Unit) {
    val viewModel: PuzzleViewModel = viewModel(key = stateKey) { PuzzleViewModel(PuzzleLevel.all[levelIndex]) }
    val image = ImageBitmap.imageResource(viewModel.level.image)
    val sound = LocalSoundManager.current

    LaunchedEffect(viewModel.solved) {
        if (viewModel.solved) {
            delay(SOLVED_DELAY_MS)
            onSolved()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val boardSize = min(maxHeight, maxWidth * 0.62f)
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
            GoalPicture(image, boardSize * 0.42f)
            PuzzleBoard(
                image = image,
                gridSize = viewModel.level.gridSize,
                turns = viewModel.turns,
                solved = viewModel.solved,
                modifier = Modifier.size(boardSize),
            ) { index ->
                if (viewModel.onTileClick(index)) sound.playEffect(R.raw.sound_pickup)
            }
        }
    }
}

@Composable
private fun GoalPicture(image: ImageBitmap, size: Dp) {
    val shape = RoundedCornerShape(16.dp)
    Image(
        bitmap = image,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(4.dp, Color.White, shape),
    )
}

/** The board uses the centred square part of the picture so that tiles can rotate. */
@Composable
private fun PuzzleBoard(
    image: ImageBitmap,
    gridSize: Int,
    turns: List<Int>,
    solved: Boolean,
    modifier: Modifier,
    onTileClick: (Int) -> Unit,
) {
    val gap by animateDpAsState(if (solved) 0.dp else 6.dp, label = "gap")
    val side = minOf(image.width, image.height)
    val left = (image.width - side) / 2
    val top = (image.height - side) / 2
    val tileSource = side / gridSize

    BoxWithConstraints(modifier) {
        val tileSize = (maxWidth - gap * (gridSize - 1)) / gridSize
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            repeat(gridSize) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(gridSize) { column ->
                        val index = row * gridSize + column
                        PuzzleTile(
                            image = image,
                            srcOffset = IntOffset(left + column * tileSource, top + row * tileSource),
                            srcSize = IntSize(tileSource, tileSource),
                            quarterTurns = turns[index],
                            solved = solved,
                            modifier = Modifier.size(tileSize),
                        ) { onTileClick(index) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PuzzleTile(
    image: ImageBitmap,
    srcOffset: IntOffset,
    srcSize: IntSize,
    quarterTurns: Int,
    solved: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = quarterTurns * 90f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 300f),
        label = "tileRotation",
    )
    Box(
        modifier
            .graphicsLayer { rotationZ = rotation }
            .clip(RoundedCornerShape(if (solved) 0.dp else 10.dp))
            .bouncyClickable(enabled = !solved, onClick = onClick),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawImage(
                image = image,
                srcOffset = srcOffset,
                srcSize = srcSize,
                dstSize = IntSize(size.width.toInt(), size.height.toInt()),
            )
        }
    }
}
