package hr.preschool.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PreschoolColorScheme = lightColorScheme(
    primary = GameColors.Orange,
    onPrimary = Color.White,
    secondary = GameColors.Blue,
    onSecondary = Color.White,
    tertiary = GameColors.Green,
    background = GameColors.Cream,
    surface = Color.White,
    onSurface = GameColors.Ink,
    onBackground = GameColors.Ink,
)

@Composable
fun PreschoolTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PreschoolColorScheme,
        typography = PreschoolTypography,
        content = content,
    )
}
