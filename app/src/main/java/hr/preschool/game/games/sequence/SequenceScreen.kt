package hr.preschool.game.games.sequence

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.preschool.game.R
import hr.preschool.game.audio.LocalSoundManager
import hr.preschool.game.ui.components.Draggable
import hr.preschool.game.ui.components.dropZone
import hr.preschool.game.ui.components.hintWiggle
import hr.preschool.game.ui.components.rememberDropZones
import hr.preschool.game.ui.components.rememberIdleHint
import hr.preschool.game.ui.components.watchTouches
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val GAP_ZONE = "gap"
private const val SOLVED_DELAY_MS = 700L

/** Find the picture that belongs where the question mark is and drag it there, or just tap it. */
@Composable
fun SequenceScreen(levelIndex: Int, stateKey: String, onSolved: () -> Unit) {
    val viewModel: SequenceViewModel = viewModel(key = stateKey) { SequenceViewModel(SequenceLevel.all[levelIndex]) }
    val level = viewModel.level
    val zones = rememberDropZones<String>()
    val sound = LocalSoundManager.current
    val scope = rememberCoroutineScope()
    val hint = rememberIdleHint()
    val shakes = remember { viewModel.options.associateWith { Animatable(0f) } }

    LaunchedEffect(viewModel.solved) {
        if (viewModel.solved) {
            delay(SOLVED_DELAY_MS)
            onSolved()
        }
    }

    fun answer(option: Int): Boolean {
        val correct = viewModel.tryAnswer(option)
        if (correct) {
            sound.playEffect(R.raw.sound_pickup)
        } else {
            sound.playEffect(R.raw.sound_drop)
            scope.launch { shakes.getValue(option).shake() }
        }
        return correct
    }

    BoxWithConstraints(Modifier.fillMaxSize().watchTouches(hint)) {
        val itemSize = min(maxWidth / (level.items.size + 0.8f), maxHeight * 0.36f)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                level.items.forEachIndexed { index, item ->
                    val isGap = index == level.missingIndex
                    Box(
                        Modifier
                            .size(itemSize)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isGap) Color.White.copy(alpha = 0.35f) else Color.Transparent)
                            .then(if (isGap) Modifier.dropZone(zones, GAP_ZONE) else Modifier)
                            .padding(6.dp),
                    ) {
                        val image = if (isGap && !viewModel.solved) R.drawable.question_mark else item
                        Image(painterResource(image), contentDescription = null, modifier = Modifier.fillMaxSize())
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                viewModel.options.forEach { option ->
                    Box(
                        Modifier
                            .size(itemSize)
                            .graphicsLayer { translationX = shakes.getValue(option).value * density }
                            .hintWiggle(hint.active && !viewModel.solved && option == level.answer),
                    ) {
                        if (!viewModel.solved || option != level.answer) {
                            Draggable(
                                onDrop = { center -> zones.findAt(center) == GAP_ZONE && answer(option) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                enabled = !viewModel.solved,
                                onDragStart = { sound.playEffect(R.raw.sound_pickup) },
                                onTap = { answer(option) },
                            ) {
                                Image(painterResource(option), contentDescription = null, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun Animatable<Float, *>.shake() {
    animateTo(
        targetValue = 0f,
        animationSpec = keyframes {
            durationMillis = 400
            -18f at 70
            18f at 160
            -10f at 250
            8f at 330
        },
    )
}
