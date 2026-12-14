package hr.preschool.game.games.alphabet

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.min
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.preschool.game.R
import hr.preschool.game.audio.LocalSoundManager
import hr.preschool.game.ui.components.Draggable
import hr.preschool.game.ui.components.SilhouetteFilter
import hr.preschool.game.ui.components.bouncyClickable
import hr.preschool.game.ui.components.dropZone
import hr.preschool.game.ui.components.hintWiggle
import hr.preschool.game.ui.components.rememberDropZones
import hr.preschool.game.ui.components.rememberIdleHint
import hr.preschool.game.ui.components.watchTouches
import kotlinx.coroutines.delay

private const val SOLVED_DELAY_MS = 1_200L

/** Drag the letter onto its shadow to hear it with a word ("A – auto"). A tap plays the word too. */
@Composable
fun AlphabetScreen(levelIndex: Int, stateKey: String, onSolved: () -> Unit) {
    val viewModel: AlphabetViewModel = viewModel(key = stateKey) { AlphabetViewModel(Letters.all[levelIndex]) }
    val letter = viewModel.letter
    val zones = rememberDropZones<String>()
    val sound = LocalSoundManager.current
    val hint = rememberIdleHint()

    LaunchedEffect(viewModel.placed) {
        if (viewModel.placed) {
            delay(SOLVED_DELAY_MS)
            onSolved()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().watchTouches(hint), contentAlignment = Alignment.Center) {
        val letterSize = min(maxHeight * 0.85f, maxWidth * 0.42f)
        Row(
            Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(letterSize).hintWiggle(hint.active && !viewModel.placed)) {
                if (!viewModel.placed) {
                    Draggable(
                        onDrop = { center ->
                            val accepted = viewModel.tryPlace(onShadow = zones.findAt(center) != null)
                            if (accepted) {
                                sound.playVoice(letter.sound)
                            } else {
                                sound.playEffect(R.raw.sound_drop)
                            }
                            accepted
                        },
                        modifier = Modifier.fillMaxSize(),
                        onDragStart = { sound.playEffect(R.raw.sound_pickup) },
                        onTap = { sound.playVoice(letter.sound) },
                    ) {
                        Image(painterResource(letter.image), contentDescription = letter.symbol, modifier = Modifier.fillMaxSize())
                    }
                }
            }
            Image(
                painter = painterResource(letter.image),
                contentDescription = null,
                colorFilter = if (viewModel.placed) null else SilhouetteFilter,
                modifier = Modifier
                    .size(letterSize)
                    .dropZone(zones, letter.symbol)
                    .bouncyClickable(enabled = viewModel.placed) { sound.playVoice(letter.sound) },
            )
        }
    }
}
