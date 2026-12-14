package hr.preschool.game.games.memory

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.preschool.game.R
import hr.preschool.game.audio.LocalSoundManager
import hr.preschool.game.ui.components.bouncyClickable
import hr.preschool.game.ui.theme.GameColors

private const val CARD_ASPECT = 1.2f
private const val FLIP_DURATION_MS = 350

@Composable
fun MemoryScreen(levelIndex: Int, stateKey: String, onSolved: () -> Unit) {
    val viewModel: MemoryViewModel = viewModel(key = stateKey) { MemoryViewModel(MemoryLevel.all[levelIndex]) }
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val completed by viewModel.completed.collectAsStateWithLifecycle()
    val sound = LocalSoundManager.current
    val level = viewModel.level

    LaunchedEffect(completed) {
        if (completed) onSolved()
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val gap = 14.dp
        val cardWidth = min(
            (maxWidth - gap * level.columns) / level.columns,
            (maxHeight - gap * level.rows) / level.rows / CARD_ASPECT,
        )
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            cards.chunked(level.columns).forEachIndexed { row, rowCards ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    rowCards.forEachIndexed { column, card ->
                        MemoryCardView(card, Modifier.size(cardWidth, cardWidth * CARD_ASPECT)) {
                            when (viewModel.onCardClick(row * level.columns + column)) {
                                FlipResult.IGNORED -> Unit
                                FlipResult.MISMATCH -> sound.playEffect(R.raw.sound_drop)
                                FlipResult.FIRST_CARD, FlipResult.MATCH -> sound.playEffect(R.raw.sound_pickup)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryCardView(card: MemoryCard, modifier: Modifier, onClick: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (card.faceUp) 180f else 0f,
        animationSpec = tween(FLIP_DURATION_MS),
        label = "flip",
    )
    val scale by animateFloatAsState(if (card.matched) 0.92f else 1f, label = "matched")

    Box(
        modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
                scaleX = scale
                scaleY = scale
            }
            .bouncyClickable(enabled = !card.faceUp, onClick = onClick),
    ) {
        if (rotation > 90f) CardFront(card) else CardBack()
    }
}

@Composable
private fun CardFront(card: MemoryCard) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { rotationY = 180f }
            .clip(shape)
            .background(Color.White)
            .border(5.dp, if (card.matched) GameColors.Green else GameColors.Yellow, shape)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(card.image), contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun CardBack() {
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Brush.linearGradient(listOf(GameColors.Purple, GameColors.Pink)))
            .border(5.dp, Color.White, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.QuestionMark,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.fillMaxSize(0.5f),
        )
    }
}
