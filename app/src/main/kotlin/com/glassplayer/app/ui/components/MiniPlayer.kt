package com.glassplayer.app.ui.components

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.player.PlayerUiState
import com.glassplayer.app.ui.glass.liquidGlass

@Composable
fun MiniPlayer(
    player: PlayerUiState,
    isEn: Boolean,
    isDark: Boolean,
    optics: GlassOptics,
    onOpen: () -> Unit,
    onPlayPause: () -> Unit,
    onLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = player.currentTrack ?: return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .liquidGlass(optics, 28.dp, isDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpen),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoverArt(track.hue1, track.hue2, 48.dp, rounded = 12.dp, artworkUri = track.artworkUri)
                Column(Modifier.weight(1f)) {
                    Text(
                        track.title(isEn),
                        color = LocalTx.current,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        track.artist(isEn),
                        color = LocalDim.current,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            EqualizerBars(playing = player.isPlaying, color = LocalAccent.current)

            GlassIconButton(
                icon = if (track.id in player.liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                onClick = onLike,
                optics = optics,
                isDark = isDark,
                selected = track.id in player.liked,
                size = 44.dp
            )

            GlassIconButton(
                icon = if (player.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                onClick = onPlayPause,
                optics = optics,
                isDark = isDark,
                size = 50.dp
            )
        }

        // Progress bar
        val rawProgress = if (player.durationMs > 0) {
            (player.positionMs.toFloat() / player.durationMs).coerceIn(0f, 1f)
        } else 0f
        val progress by androidx.compose.animation.core.animateFloatAsState(
            targetValue = rawProgress,
            animationSpec = androidx.compose.animation.core.tween(280, easing = androidx.compose.animation.core.LinearEasing),
            label = "miniProgress"
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 40.dp, vertical = 6.dp)
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(LocalRail.current)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(LocalTx.current)
            )
        }
    }
}
