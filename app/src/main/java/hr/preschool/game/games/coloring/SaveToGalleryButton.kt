package hr.preschool.game.games.coloring

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import hr.preschool.game.R
import hr.preschool.game.ui.components.RoundIconButton
import hr.preschool.game.ui.theme.GameColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MESSAGE_DURATION_MS = 2_500L

/** Saves the picture into the gallery and briefly shows the result. Android 8–9 asks for storage access first. */
@Composable
fun SaveToGalleryButton(renderPicture: () -> Bitmap?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<SaveResult?>(null) }

    fun save() {
        val picture = renderPicture() ?: return
        saving = true
        scope.launch {
            result = if (GallerySaver.save(context, picture)) SaveResult.SAVED else SaveResult.FAILED
            saving = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) save() else result = SaveResult.FAILED
    }

    LaunchedEffect(result) {
        if (result != null) {
            delay(MESSAGE_DURATION_MS)
            result = null
        }
    }

    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AnimatedVisibility(visible = result != null, enter = fadeIn() + scaleIn(), exit = fadeOut()) {
            result?.let { SaveResultBadge(it) }
        }
        RoundIconButton(
            icon = Icons.Rounded.Download,
            contentDescription = stringResource(R.string.action_save),
            color = GameColors.Teal,
            size = 56.dp,
            enabled = !saving,
            onClick = {
                if (needsStoragePermission(context)) {
                    permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    save()
                }
            },
        )
    }
}

private enum class SaveResult(@StringRes val message: Int, val color: Color) {
    SAVED(R.string.saved_to_gallery, GameColors.Green),
    FAILED(R.string.save_failed, GameColors.Red),
}

@Composable
private fun SaveResultBadge(result: SaveResult) {
    Text(
        text = stringResource(result.message),
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(result.color)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

private fun needsStoragePermission(context: Context) =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
        PackageManager.PERMISSION_GRANTED
