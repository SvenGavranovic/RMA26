package hr.preschool.game.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hr.preschool.game.R
import hr.preschool.game.games.Game
import hr.preschool.game.ui.components.OutlinedTitle
import hr.preschool.game.ui.components.RoundIconButton
import hr.preschool.game.ui.components.bouncyClickable
import hr.preschool.game.ui.settings.SettingsViewModel
import hr.preschool.game.ui.theme.GameColors

@Composable
fun HomeScreen(
    settingsViewModel: SettingsViewModel,
    onGameSelected: (Game) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.background_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTitle(stringResource(R.string.app_name), Modifier.weight(1f).padding(start = 8.dp))
                RoundIconButton(
                    icon = if (settings.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    contentDescription = stringResource(R.string.settings_music),
                    onClick = { settingsViewModel.setMusicEnabled(!settings.musicEnabled) },
                    color = if (settings.musicEnabled) GameColors.Purple else GameColors.Ink.copy(alpha = 0.6f),
                )
                RoundIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.settings),
                    onClick = onOpenSettings,
                    color = GameColors.Blue,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            Game.entries.chunked(3).forEach { rowGames ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rowGames.forEach { game ->
                        GameTile(game, Modifier.weight(1f)) { onGameSelected(game) }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTile(game: Game, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.fillMaxSize().bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(game.icon),
                contentDescription = null,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            Text(
                text = stringResource(game.title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = game.color,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
