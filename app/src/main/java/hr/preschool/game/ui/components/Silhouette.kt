package hr.preschool.game.ui.components

import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import hr.preschool.game.ui.theme.GameColors

/** Tints a picture into the dark shadow used as a drop target. */
val SilhouetteFilter = ColorFilter.tint(GameColors.Shadow, BlendMode.SrcIn)
