package hr.preschool.game.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import hr.preschool.game.R

/** Fredoka (SIL Open Font License); regular text uses the Medium weight. */
val Fredoka = FontFamily(
    Font(R.font.fredoka_medium, FontWeight.Normal),
    Font(R.font.fredoka_medium, FontWeight.Medium),
    Font(R.font.fredoka_semibold, FontWeight.SemiBold),
    Font(R.font.fredoka_bold, FontWeight.Bold),
)

private fun TextStyle.withFredoka() = copy(fontFamily = Fredoka)

val PreschoolTypography = Typography().run {
    copy(
        displayLarge = displayLarge.withFredoka(),
        displayMedium = displayMedium.withFredoka(),
        displaySmall = displaySmall.withFredoka(),
        headlineLarge = headlineLarge.withFredoka(),
        headlineMedium = headlineMedium.withFredoka(),
        headlineSmall = headlineSmall.withFredoka(),
        titleLarge = titleLarge.withFredoka(),
        titleMedium = titleMedium.withFredoka(),
        titleSmall = titleSmall.withFredoka(),
        bodyLarge = bodyLarge.withFredoka(),
        bodyMedium = bodyMedium.withFredoka(),
        bodySmall = bodySmall.withFredoka(),
        labelLarge = labelLarge.withFredoka(),
        labelMedium = labelMedium.withFredoka(),
        labelSmall = labelSmall.withFredoka(),
    )
}
