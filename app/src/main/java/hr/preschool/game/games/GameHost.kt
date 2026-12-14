package hr.preschool.game.games

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import hr.preschool.game.PreschoolApp
import hr.preschool.game.games.alphabet.AlphabetScreen
import hr.preschool.game.games.coloring.ColoringScreen
import hr.preschool.game.games.memory.MemoryScreen
import hr.preschool.game.games.numbers.NumbersScreen
import hr.preschool.game.games.puzzle.PuzzleScreen
import hr.preschool.game.games.sequence.SequenceScreen
import hr.preschool.game.ui.components.GameScaffold
import hr.preschool.game.ui.components.VictoryOverlay
import kotlinx.coroutines.launch

/**
 * Hosts one level: shows the game and, once it is solved, saves the progress and shows the
 * "Bravo!" popup. Every replay gets a new [stateKey] and therefore fresh ViewModel state.
 */
@Composable
fun GameHost(game: Game, level: Int, onNextLevel: () -> Unit, onExit: () -> Unit) {
    val app = LocalContext.current.applicationContext as PreschoolApp
    val scope = rememberCoroutineScope()
    var round by rememberSaveable { mutableIntStateOf(0) }
    var solved by rememberSaveable { mutableStateOf(false) }

    val onSolved: () -> Unit = {
        if (!solved) {
            solved = true
            scope.launch { app.settingsRepository.markLevelCompleted(game, level) }
        }
    }

    Box(Modifier.fillMaxSize()) {
        key(round) {
            val stateKey = "$game-$level-$round"
            when (game) {
                Game.COLORING -> ColoringScreen(level, stateKey, onBack = onExit)
                Game.SEQUENCE -> GameScaffold(onBack = onExit) { SequenceScreen(level, stateKey, onSolved) }
                Game.NUMBERS -> GameScaffold(onBack = onExit) { NumbersScreen(level, stateKey, onSolved) }
                Game.ALPHABET -> GameScaffold(onBack = onExit) { AlphabetScreen(level, stateKey, onSolved) }
                Game.MEMORY -> GameScaffold(onBack = onExit) { MemoryScreen(level, stateKey, onSolved) }
                Game.PUZZLE -> GameScaffold(onBack = onExit) { PuzzleScreen(level, stateKey, onSolved) }
            }
        }

        if (solved) {
            VictoryOverlay(
                hasNext = level + 1 < game.levels.size,
                onReplay = {
                    solved = false
                    round++
                },
                onNext = onNextLevel,
                onLevels = onExit,
            )
        }
    }
}
