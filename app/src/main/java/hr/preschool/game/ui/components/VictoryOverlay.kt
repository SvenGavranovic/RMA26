package hr.preschool.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.preschool.game.R
import hr.preschool.game.ui.theme.GameColors

/** "Bravo!" popup with confetti, shown when a level is finished. Touches never reach the game below it. */
@Composable
fun VictoryOverlay(
    hasNext: Boolean,
    onReplay: () -> Unit,
    onNext: () -> Unit,
    onLevels: () -> Unit,
) {
    val popIn = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) { popIn.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 250f)) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.graphicsLayer {
                scaleX = popIn.value
                scaleY = popIn.value
            },
            shape = RoundedCornerShape(36.dp),
            color = GameColors.Cream,
            shadowElevation = 16.dp,
        ) {
            Column(
                Modifier.padding(horizontal = 48.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Stars()
                OutlinedTitle(stringResource(R.string.victory), color = GameColors.Green, fontSize = 52.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    RoundIconButton(Icons.Rounded.GridView, stringResource(R.string.action_home), onLevels, color = GameColors.Blue)
                    RoundIconButton(Icons.Rounded.Refresh, stringResource(R.string.action_play_again), onReplay, color = GameColors.Purple)
                    if (hasNext) {
                        RoundIconButton(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            stringResource(R.string.action_next),
                            onNext,
                            color = GameColors.Green,
                            size = 84.dp,
                        )
                    }
                }
            }
        }
        Confetti(Modifier.fillMaxSize())
    }
}

@Composable
private fun Stars() {
    val transition = rememberInfiniteTransition(label = "stars")
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        repeat(3) { index ->
            val pulse by transition.animateFloat(
                initialValue = 0.85f,
                targetValue = 1.1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(index * 200),
                ),
                label = "star$index",
            )
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = GameColors.Yellow,
                modifier = Modifier
                    .size(if (index == 1) 84.dp else 64.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                        rotationZ = (index - 1) * 12f
                    },
            )
        }
    }
}
