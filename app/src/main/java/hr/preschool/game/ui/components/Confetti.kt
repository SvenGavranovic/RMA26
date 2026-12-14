package hr.preschool.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import hr.preschool.game.ui.theme.GameColors
import kotlin.math.sin
import kotlin.random.Random

private const val PIECE_COUNT = 90
private const val DURATION_MS = 4_000
private const val MAX_START_DELAY = 0.45f

private val confettiColors = listOf(
    GameColors.Red,
    GameColors.Orange,
    GameColors.Yellow,
    GameColors.Green,
    GameColors.Blue,
    GameColors.Purple,
    GameColors.Pink,
    GameColors.Teal,
)

/** [x] and [delay] are fractions of the screen width and of the whole animation. */
private class ConfettiPiece(
    val x: Float,
    val delay: Float,
    val swayPhase: Float,
    val spins: Float,
    val sizeDp: Float,
    val color: Color,
)

private fun randomPiece(random: Random) = ConfettiPiece(
    x = random.nextFloat(),
    delay = random.nextFloat() * MAX_START_DELAY,
    swayPhase = random.nextFloat() * 2f * Math.PI.toFloat(),
    spins = random.nextFloat() * 4f - 2f,
    sizeDp = 8f + random.nextFloat() * 8f,
    color = confettiColors.random(random),
)

/**
 * Paper pieces that fall over the screen once. One animated progress value drives every piece,
 * and it is read only in the draw phase, so the animation redraws without recomposing.
 */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val pieces = remember { List(PIECE_COUNT) { randomPiece(Random.Default) } }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(DURATION_MS, easing = LinearEasing)) }

    Canvas(modifier) {
        val swayPx = 24.dp.toPx()
        pieces.forEach { piece ->
            val fall = (progress.value - piece.delay) / (1f - MAX_START_DELAY)
            if (fall !in 0f..1f) return@forEach

            val pieceSize = piece.sizeDp.dp.toPx()
            val center = Offset(
                x = piece.x * size.width + sin(fall * 8f + piece.swayPhase) * swayPx,
                y = -pieceSize + fall * (size.height + 2 * pieceSize),
            )
            rotate(degrees = fall * piece.spins * 360f, pivot = center) {
                drawRect(
                    color = piece.color,
                    topLeft = center - Offset(pieceSize / 2, pieceSize * 0.3f),
                    size = Size(pieceSize, pieceSize * 0.6f),
                )
            }
        }
    }
}
