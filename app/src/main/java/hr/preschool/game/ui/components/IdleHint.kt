package hr.preschool.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import kotlin.math.abs

private const val IDLE_DELAY_MS = 5_000L
private const val WIGGLE_PAUSE_MS = 900L

/**
 * Turns [active] on after [IDLE_DELAY_MS] without a touch inside [Modifier.watchTouches],
 * and off again with the next touch.
 */
class IdleHint {
    internal var touches by mutableIntStateOf(0)

    var active by mutableStateOf(false)
        internal set
}

@Composable
fun rememberIdleHint(): IdleHint {
    val hint = remember { IdleHint() }
    LaunchedEffect(hint.touches) {
        hint.active = false
        delay(IDLE_DELAY_MS)
        hint.active = true
    }
    return hint
}

/** Counts touches in the [PointerEventPass.Initial] pass without consuming them, so children still get every event. */
fun Modifier.watchTouches(hint: IdleHint): Modifier = pointerInput(hint) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.type == PointerEventType.Press) hint.touches++
        }
    }
}

/** Repeating wiggle that points at the element the child should use next. */
fun Modifier.hintWiggle(active: Boolean): Modifier = composed {
    val angle = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (!active) {
            angle.animateTo(0f, tween(150))
            return@LaunchedEffect
        }
        while (true) {
            angle.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 700
                    -12f at 100
                    12f at 250
                    -8f at 400
                    6f at 550
                },
            )
            delay(WIGGLE_PAUSE_MS)
        }
    }
    graphicsLayer {
        rotationZ = angle.value
        val scale = 1f + abs(angle.value) / 100f
        scaleX = scale
        scaleY = scale
    }
}
