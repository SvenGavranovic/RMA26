package hr.preschool.game.ui.levels

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hr.preschool.game.games.Game
import hr.preschool.game.games.LevelPreview
import hr.preschool.game.ui.components.GameScaffold
import hr.preschool.game.ui.components.OutlinedTitle
import hr.preschool.game.ui.components.bouncyClickable
import hr.preschool.game.ui.settings.SettingsViewModel
import hr.preschool.game.ui.theme.GameColors

private const val MAX_SINGLE_ROW_LEVELS = 8

@Composable
fun LevelSelectScreen(
    game: Game,
    settingsViewModel: SettingsViewModel,
    onLevelSelected: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val levels = game.levels
    val columns = if (levels.size > MAX_SINGLE_ROW_LEVELS) GridCells.Adaptive(110.dp) else GridCells.Fixed(levels.size)

    GameScaffold(onBack = onBack) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedTitle(stringResource(game.title), color = game.color)
            LazyVerticalGrid(
                columns = columns,
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                itemsIndexed(levels) { index, preview ->
                    LevelTile(preview, completed = settings.isCompleted(game, index)) { onLevelSelected(index) }
                }
            }
        }
    }
}

@Composable
private fun LevelTile(preview: LevelPreview, completed: Boolean, onClick: () -> Unit) {
    Box {
        Surface(
            modifier = Modifier.aspectRatio(1f).bouncyClickable(onClick = onClick),
            shape = RoundedCornerShape(24.dp),
            color = GameColors.Cream,
            shadowElevation = 6.dp,
        ) {
            Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                when (preview) {
                    is LevelPreview.Picture -> Image(
                        painter = painterResource(preview.image),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                    )
                    is LevelPreview.Grid -> CardGrid(preview.columns, preview.rows)
                }
            }
        }
        if (completed) {
            Icon(
                Icons.Rounded.Star,
                contentDescription = null,
                tint = GameColors.Yellow,
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(40.dp),
            )
        }
    }
}

/** Preview of a memory level: as many little cards as the level has. */
@Composable
private fun CardGrid(columns: Int, rows: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(columns) {
                    Box(
                        Modifier
                            .size(width = 26.dp, height = 32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(GameColors.Purple),
                    )
                }
            }
        }
    }
}
