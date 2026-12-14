package hr.preschool.game.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hr.preschool.game.R
import hr.preschool.game.ui.components.GameScaffold
import hr.preschool.game.ui.components.OutlinedTitle
import hr.preschool.game.ui.components.bouncyClickable
import hr.preschool.game.ui.theme.GameColors

private const val SWITCH_SCALE = 1.3f
private const val FLAG_ASPECT_RATIO = 1.5f

private val ItalyGreen = Color(0xFF009246)
private val ItalyRed = Color(0xFFCE2B37)
private val SpainRed = Color(0xFFAA151B)
private val SpainYellow = Color(0xFFF1BF00)

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val configuration = LocalConfiguration.current
    val currentLanguage = remember(configuration) { viewModel.currentLanguage() }

    GameScaffold(onBack = onBack, background = R.drawable.background_main) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTitle(stringResource(R.string.settings), color = GameColors.Blue)
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = GameColors.Cream,
                shadowElevation = 8.dp,
            ) {
                Column(
                    Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                        ToggleRow(
                            icon = Icons.Rounded.MusicNote,
                            label = stringResource(R.string.settings_music),
                            checked = settings.musicEnabled,
                            onChange = viewModel::setMusicEnabled,
                            modifier = Modifier.weight(1f),
                        )
                        ToggleRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            label = stringResource(R.string.settings_sounds),
                            checked = settings.soundsEnabled,
                            onChange = viewModel::setSoundsEnabled,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        stringResource(R.string.settings_language),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { language ->
                            LanguageButton(
                                language = language,
                                selected = language == currentLanguage,
                                onClick = { if (language != currentLanguage) viewModel.setLanguage(language) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = GameColors.Purple, modifier = Modifier.size(40.dp))
        Text(
            label,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            modifier = Modifier
                .scale(SWITCH_SCALE)
                .padding(end = 8.dp),
            colors = SwitchDefaults.colors(checkedTrackColor = GameColors.Green),
        )
    }
}

@Composable
private fun LanguageButton(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier.bouncyClickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .widthIn(max = 96.dp)
                .fillMaxWidth()
                .aspectRatio(FLAG_ASPECT_RATIO)
                .clip(shape)
                .border(if (selected) 5.dp else 1.dp, if (selected) GameColors.Orange else Color.LightGray, shape),
        ) {
            Flag(language)
        }
        Text(
            language.nativeName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) GameColors.Orange else GameColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Flag(language: AppLanguage) {
    val image = language.flag
    if (image != null) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        return
    }
    Canvas(Modifier.fillMaxSize()) {
        when (language) {
            AppLanguage.ITALIAN -> listOf(ItalyGreen, Color.White, ItalyRed).forEachIndexed { i, color ->
                drawRect(color, topLeft = Offset(size.width / 3 * i, 0f), size = Size(size.width / 3 + 1, size.height))
            }
            AppLanguage.SPANISH -> {
                drawRect(SpainRed)
                drawRect(SpainYellow, topLeft = Offset(0f, size.height / 4), size = Size(size.width, size.height / 2))
            }
            else -> Unit
        }
    }
}
