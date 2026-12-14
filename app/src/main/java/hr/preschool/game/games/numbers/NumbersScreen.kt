package hr.preschool.game.games.numbers

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.preschool.game.R
import hr.preschool.game.audio.LocalSoundManager
import hr.preschool.game.ui.components.DropZones
import hr.preschool.game.ui.components.Draggable
import hr.preschool.game.ui.components.SilhouetteFilter
import hr.preschool.game.ui.components.dropZone
import hr.preschool.game.ui.components.hintWiggle
import hr.preschool.game.ui.components.rememberDropZones
import hr.preschool.game.ui.components.rememberIdleHint
import hr.preschool.game.ui.components.watchTouches
import kotlinx.coroutines.delay

private const val SOLVED_DELAY_MS = 1_200L

/** Drag every coloured number onto its shadow; each placed number is read out loud. */
@Composable
fun NumbersScreen(levelIndex: Int, stateKey: String, onSolved: () -> Unit) {
    val viewModel: NumbersViewModel = viewModel(key = stateKey) {
        NumbersViewModel(NumbersLevels.pieceCounts[levelIndex])
    }
    val zones = rememberDropZones<Int>()
    val sound = LocalSoundManager.current
    val hint = rememberIdleHint()
    val hintDigit = viewModel.pieces.firstOrNull { it !in viewModel.placed }.takeIf { hint.active }

    LaunchedEffect(viewModel.completed) {
        if (viewModel.completed) {
            delay(SOLVED_DELAY_MS)
            onSolved()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().watchTouches(hint)) {
        val itemSize = min(maxHeight * 0.4f, maxWidth / (viewModel.shadows.size + 0.6f))
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                viewModel.shadows.forEach { digit ->
                    NumberShadow(digit, placed = digit in viewModel.placed, zones = zones, size = itemSize, hinted = digit == hintDigit)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                viewModel.pieces.forEach { digit ->
                    Box(Modifier.size(itemSize).hintWiggle(digit == hintDigit)) {
                        if (digit !in viewModel.placed) {
                            Draggable(
                                onDrop = { center ->
                                    val accepted = viewModel.tryPlace(digit, zones.findAt(center))
                                    if (accepted) {
                                        sound.playVoice(NumbersLevels.digitSound(digit))
                                    } else {
                                        sound.playEffect(R.raw.sound_drop)
                                    }
                                    accepted
                                },
                                modifier = Modifier.fillMaxSize(),
                                onDragStart = { sound.playEffect(R.raw.sound_pickup) },
                                onTap = { sound.playVoice(NumbersLevels.digitSound(digit)) },
                            ) {
                                Image(
                                    painter = painterResource(NumbersLevels.digitImage(digit)),
                                    contentDescription = digit.toString(),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberShadow(digit: Int, placed: Boolean, zones: DropZones<Int>, size: Dp, hinted: Boolean) {
    Image(
        painter = painterResource(NumbersLevels.digitImage(digit)),
        contentDescription = null,
        colorFilter = if (placed) null else SilhouetteFilter,
        modifier = Modifier
            .size(size)
            .dropZone(zones, digit)
            .hintWiggle(hinted),
    )
}
