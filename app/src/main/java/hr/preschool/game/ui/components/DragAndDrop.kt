package hr.preschool.game.ui.components

import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val DRAGGED_SCALE = 1.15f
private const val DRAGGED_Z_INDEX = 10f
private const val DEFAULT_TOLERANCE = 0.25f

/**
 * Screen positions of the drop targets. A target counts as hit when the dropped piece's
 * centre is inside it, enlarged by [DEFAULT_TOLERANCE] to help small fingers.
 */
class DropZones<K> {
    private val zones = mutableMapOf<K, Rect>()

    fun update(key: K, bounds: Rect) {
        zones[key] = bounds
    }

    fun findAt(point: Offset, tolerance: Float = DEFAULT_TOLERANCE): K? = zones.entries
        .filter { (_, rect) -> rect.inflate(rect.minDimension * tolerance).contains(point) }
        .minByOrNull { (_, rect) -> (rect.center - point).getDistanceSquared() }
        ?.key
}

@Composable
fun <K> rememberDropZones() = remember { DropZones<K>() }

fun <K> Modifier.dropZone(zones: DropZones<K>, key: K): Modifier =
    onGloballyPositioned { zones.update(key, it.boundsInRoot()) }

/**
 * An element the child can drag. [onDrop] receives the element's centre in root coordinates
 * and returns whether the drop was accepted; a rejected element springs back to its place.
 */
@Composable
fun Draggable(
    onDrop: (centerInRoot: Offset) -> Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDragStart: () -> Unit = {},
    onTap: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val currentOnDrop by rememberUpdatedState(onDrop)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnTap by rememberUpdatedState(onTap)

    var restBounds by remember { mutableStateOf(Rect.Zero) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    var returnJob by remember { mutableStateOf<Job?>(null) }
    val scale by animateFloatAsState(
        targetValue = if (dragging) DRAGGED_SCALE else 1f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "dragScale",
    )

    fun springBack() {
        val from = dragOffset
        returnJob = scope.launch {
            animate(
                typeConverter = Offset.VectorConverter,
                initialValue = from,
                targetValue = Offset.Zero,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 300f),
            ) { value, _ -> dragOffset = value }
        }
    }

    Box(
        modifier
            .onGloballyPositioned { restBounds = it.boundsInRoot() }
            .zIndex(if (dragging || dragOffset != Offset.Zero) DRAGGED_Z_INDEX else 0f)
            .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        returnJob?.cancel()
                        dragging = true
                        currentOnDragStart()
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        dragOffset += amount
                    },
                    onDragEnd = {
                        dragging = false
                        if (currentOnDrop(restBounds.center + dragOffset)) {
                            dragOffset = Offset.Zero
                        } else {
                            springBack()
                        }
                    },
                    onDragCancel = {
                        dragging = false
                        springBack()
                    },
                )
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { currentOnTap?.invoke() }
            },
    ) {
        content()
    }
}
