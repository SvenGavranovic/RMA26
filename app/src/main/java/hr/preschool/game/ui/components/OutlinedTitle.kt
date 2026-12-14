package hr.preschool.game.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import hr.preschool.game.ui.theme.GameColors

private const val OUTLINE_WIDTH = 14f

/** Cartoon-style title: coloured text with a thick white outline. */
@Composable
fun OutlinedTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = GameColors.Orange,
    fontSize: TextUnit = 40.sp,
) {
    val style = MaterialTheme.typography.displaySmall.copy(fontSize = fontSize, fontWeight = FontWeight.Bold)
    Box(modifier) {
        Text(text, style = style.merge(TextStyle(color = Color.White, drawStyle = Stroke(width = OUTLINE_WIDTH))))
        Text(text, style = style, color = color)
    }
}
