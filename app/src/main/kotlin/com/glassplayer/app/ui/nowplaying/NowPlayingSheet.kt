package com.glassplayer.app.ui.nowplaying

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import com.glassplayer.app.ui.components.staggerIn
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

        androidx.compose.animation.AnimatedContent(
            targetState = showQueue,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            transitionSpec = {
                (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(280, 90)) +
                    androidx.compose.animation.scaleIn(
                        androidx.compose.animation.core.spring(0.8f, androidx.compose.animation.core.Spring.StiffnessLow),
                        initialScale = 0.88f
                    )) togetherWith
                    (androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(160)) +
                        androidx.compose.animation.scaleOut(
                            androidx.compose.animation.core.tween(220), targetScale = 0.9f
                        ))
            },
            label = "artQueue"
        ) { queueMode ->
            if (!queueMode) {
                // Artwork: breathes while playing, floats gently, swipes when the track changes
                val breathe by animateFloatAsState(
                    targetValue = if (player.isPlaying) 1f else 0.84f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
                    label = "breathe"
                )
                val inf = rememberInfiniteTransition(label = "float")
                val floatY by inf.animateFloat(
                    initialValue = -7f,
                    targetValue = 7f,
                    animationSpec = infiniteRepeatable(
                        tween(2800, easing = FastOutSlowInEasing),
                        RepeatMode.Reverse
                    ),
                    label = "floatY"
                )
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    androidx.compose.animation.AnimatedContent(
                        targetState = track.id,
                        transitionSpec = {
                            (androidx.compose.animation.slideInHorizontally(
                                spring(0.8f, Spring.StiffnessLow)
                            ) { it } + androidx.compose.animation.fadeIn() +
                                androidx.compose.animation.scaleIn(initialScale = 0.75f)) togetherWith
                                (androidx.compose.animation.slideOutHorizontally(tween(300)) { -it } +
                                    androidx.compose.animation.fadeOut(tween(200)) +
                                    androidx.compose.animation.scaleOut(targetScale = 0.75f))
                        },
                        label = "artSwap"
                    ) { id ->
                        val t = SampleData.tracks.getOrNull(id) ?: track
                        CoverArt(
                            hue1 = t.hue1,
                            hue2 = t.hue2,
                            size = 280.dp,
                            rounded = 22.dp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = breathe
                                scaleY = breathe
                                translationY = floatY * ((breathe - 0.84f) / 0.16f) * density.density
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(player.queue) { idx, t ->
                        TrackRow(
                            track = t,
                            isEn = isEn,
                            isSelected = idx == player.currentIndex,
                            isDark = isDark,
                            optics = optics,
                            playing = player.isPlaying,
                            modifier = Modifier.staggerIn(idx.coerceAtMost(8), 40),
                            onClick = { onTrackInQueue(idx) }
                        )
                    }
                }
            }
        }

        // Title + like
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.animation.AnimatedContent(
                targetState = track.id,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (androidx.compose.animation.slideInVertically(tween(320)) { it / 2 } +
                        androidx.compose.animation.fadeIn(tween(260, 60))) togetherWith
                        (androidx.compose.animation.slideOutVertically(tween(240)) { -it / 2 } +
                            androidx.compose.animation.fadeOut(tween(160)))
                },
                label = "titleSwap"
            ) { id ->
                val tr = SampleData.tracks.getOrNull(id) ?: track
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        tr.title(isEn),
                        color = LocalTx.current,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 23.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        tr.artist(isEn),
                        color = LocalDim.current,
                        fontSize = 14.sp
                    )
                }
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

        var dragging by remember { mutableStateOf(false) }
        val shownProgress by animateFloatAsState(
            targetValue = progress,
            animationSpec = if (dragging) snap() else tween(280, easing = LinearEasing),
            label = "seekProgress"
        )
        val knob by animateDpAsState(
            targetValue = if (dragging) 48.dp else 36.dp,
            animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
            label = "knob"
        )
        val barH by animateDpAsState(
            targetValue = if (dragging) 12.dp else 8.dp,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
            label = "barH"
        )

        Column(Modifier.padding(horizontal = 4.dp)) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .pointerInput(player.durationMs) {
                        detectDragGestures(
                            onDragStart = { dragging = true },
                            onDragEnd = { dragging = false },
                            onDragCancel = { dragging = false }
                        ) { change, _ ->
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
                        .height(barH)
                        .clip(RoundedCornerShape(6.dp))
                        .background(LocalRail.current)
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(shownProgress)
                            .background(LocalTx.current)
                    )
                }
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = trackWidth * shownProgress - knob / 2)
                        .size(knob)
                        .liquidGlass(optics, knob / 2, isDark, type = 1f, zoom = 1.12f, veil = 0f)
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
