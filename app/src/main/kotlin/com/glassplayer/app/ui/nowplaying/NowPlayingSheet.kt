package com.glassplayer.app.ui.nowplaying

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.data.RepeatMode
import com.glassplayer.app.data.SampleData
import com.glassplayer.app.player.PlayerUiState
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.components.CoverArt
import com.glassplayer.app.ui.components.GlassIconButton
import com.glassplayer.app.ui.components.TrackRow
import com.glassplayer.app.ui.glass.liquidGlass

@Composable
fun NowPlayingSheet(
    player: PlayerUiState,
    language: AppLanguage,
    isDark: Boolean,
    optics: GlassOptics,
    showQueue: Boolean,
    onClose: () -> Unit,
    onToggleQueue: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onLike: () -> Unit,
    onSeek: (Long) -> Unit,
    onTrackInQueue: (Int) -> Unit,
    onSoon: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = player.currentTrack ?: return
    val isEn = language == AppLanguage.EN
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.Filled.KeyboardArrowDown,
                onClick = onClose,
                optics = optics,
                isDark = isDark
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    Strings.t(language, "playingFrom"),
                    color = LocalDim.current,
                    fontSize = 11.sp
                )
                Text(
                    if (player.playlistId >= 0)
                        SampleData.playlists.getOrNull(player.playlistId)?.name(isEn) ?: Strings.t(language, "allSongs")
                    else Strings.t(language, "allSongs"),
                    color = LocalTx.current,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            GlassIconButton(
                icon = Icons.Filled.MoreHoriz,
                onClick = onSoon,
                optics = optics,
                isDark = isDark
            )
        }

        if (!showQueue) {
            // Artwork
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CoverArt(
                    hue1 = track.hue1,
                    hue2 = track.hue2,
                    size = 280.dp,
                    rounded = 22.dp
                )
            }
        } else {
            // Queue
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(player.queue) { idx, t ->
                    TrackRow(
                        track = t,
                        isEn = isEn,
                        isSelected = idx == player.currentIndex,
                        isDark = isDark,
                        optics = optics,
                        onClick = { onTrackInQueue(idx) }
                    )
                }
            }
        }

        // Title + like
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    track.title(isEn),
                    color = LocalTx.current,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    track.artist(isEn),
                    color = LocalDim.current,
                    fontSize = 14.sp
                )
            }
            GlassIconButton(
                icon = if (track.id in player.liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                onClick = onLike,
                optics = optics,
                isDark = isDark,
                selected = track.id in player.liked
            )
        }

        // Seek bar
        val progress = if (player.durationMs > 0)
            (player.positionMs.toFloat() / player.durationMs).coerceIn(0f, 1f)
        else 0f

        Column(Modifier.padding(horizontal = 4.dp)) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .pointerInput(player.durationMs) {
                        detectDragGestures { change, _ ->
                            val w = size.width.toFloat()
                            if (w > 0 && player.durationMs > 0) {
                                val p = (change.position.x / w).coerceIn(0f, 1f)
                                onSeek((p * player.durationMs).toLong())
                            }
                        }
                    }
                    .clickable { /* handled by drag */ }
            ) {
                val trackWidth = maxWidth
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(LocalRail.current)
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(LocalTx.current)
                    )
                }
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = trackWidth * progress - 18.dp)
                        .size(36.dp)
                        .liquidGlass(optics, 18.dp, isDark)
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(Strings.formatMs(player.positionMs, isEn), color = LocalDim.current, fontSize = 12.sp)
                Text(Strings.formatMs(player.durationMs, isEn), color = LocalDim.current, fontSize = 12.sp)
            }
        }

        // Controls
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.Filled.Shuffle,
                onClick = onShuffle,
                optics = optics,
                isDark = isDark,
                selected = player.shuffle,
                size = 54.dp
            )
            GlassIconButton(
                icon = Icons.Filled.SkipPrevious,
                onClick = onPrev,
                optics = optics,
                isDark = isDark,
                size = 54.dp
            )
            GlassIconButton(
                icon = if (player.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                onClick = onPlayPause,
                optics = optics,
                isDark = isDark,
                selected = player.isPlaying,
                size = 82.dp
            )
            GlassIconButton(
                icon = Icons.Filled.SkipNext,
                onClick = onNext,
                optics = optics,
                isDark = isDark,
                size = 54.dp
            )
            GlassIconButton(
                icon = Icons.Filled.Repeat,
                onClick = onRepeat,
                optics = optics,
                isDark = isDark,
                selected = player.repeat != RepeatMode.OFF,
                size = 54.dp
            )
        }

        // Bottom actions
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassIconButton(Icons.Filled.Devices, onSoon, optics, isDark, size = 46.dp)
            GlassIconButton(Icons.Filled.Share, onSoon, optics, isDark, size = 46.dp)
            GlassIconButton(
                Icons.Filled.QueueMusic,
                onToggleQueue,
                optics,
                isDark,
                selected = showQueue,
                size = 46.dp
            )
        }
    }
}
