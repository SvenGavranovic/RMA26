package hr.preschool.game.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import hr.preschool.game.R
import hr.preschool.game.ui.theme.GameColors

/**
 * Common screen layout: a full-screen background, a back button with optional extra
 * controls on the left and the screen content next to it.
 */
@Composable
fun GameScaffold(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes background: Int = R.drawable.background_green,
    backgroundColor: Color? = null,
    sideContent: @Composable () -> Unit = {},
    content: @Composable RowScope.() -> Unit,
) {
    Box(modifier.fillMaxSize()) {
        if (backgroundColor != null) {
            Box(Modifier.fillMaxSize().background(backgroundColor))
        } else {
            Image(
                painter = painterResource(background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Row(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(12.dp),
        ) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .padding(end = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RoundIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    onClick = onBack,
                    color = GameColors.Blue,
                )
                sideContent()
            }
            content()
        }
    }
}
