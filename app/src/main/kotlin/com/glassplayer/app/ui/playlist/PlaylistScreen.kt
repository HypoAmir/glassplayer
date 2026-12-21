package com.glassplayer.app.ui.playlist

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.glassplayer.app.ui.components.staggerIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.data.Playlist
import com.glassplayer.app.data.SampleData
import com.glassplayer.app.data.Track
import com.glassplayer.app.player.PlayerUiState
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.components.CoverArt
import com.glassplayer.app.ui.components.GlassIconButton
import com.glassplayer.app.ui.components.TrackRow

@Composable
fun PlaylistScreen(
    playlist: Playlist,
    language: AppLanguage,
    isDark: Boolean,
    optics: GlassOptics,
    player: PlayerUiState,\n    tracks: List<Track>,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onTrackClick: (Track, List<Track>) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = language == AppLanguage.EN
    val playlistTracks = if (playlist.trackIds == null) tracks.filter { it.id in player.liked } else emptyList()
    val totalSec = playlistTracks.sumOf { it.durationSec }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onClick = onBack,
                optics = optics,
                isDark = isDark
            )
        }

        CoverArt(
            hue1 = playlist.hue1,
            hue2 = playlist.hue2,
            size = 200.dp,
            rounded = 22.dp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .staggerIn(0)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.staggerIn(1)) {
            Text(
                playlist.name(isEn),
                color = LocalTx.current,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )
            Text(
                playlist.desc(isEn),
                color = LocalDim.current,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "${playlistTracks.size} ${Strings.t(language, "songs")} • ${totalSec / 60} ${Strings.t(language, "min")}",
                color = LocalDim.current,
                fontSize = 12.sp
            )
        }

        Row(
            modifier = Modifier.staggerIn(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = if (player.isPlaying && player.playlistId == playlist.id) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                onClick = onPlay,
                optics = optics,
                isDark = isDark,
                selected = player.isPlaying && player.playlistId == playlist.id,
                size = 68.dp
            )
            GlassIconButton(
                icon = Icons.Filled.Shuffle,
                onClick = onShuffle,
                optics = optics,
                isDark = isDark,
                selected = player.shuffle,
                size = 46.dp
            )
        }

        if (playlistTracks.isEmpty()) {
            Text(
                Strings.t(language, "likedEmpty"),
                color = LocalDim.current,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                textAlign = TextAlign.Center
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(playlistTracks) { i, track ->
                    TrackRow(
                        track = track,
                        isEn = isEn,
                        isSelected = track.id == player.currentTrack?.id,
                        isDark = isDark,
                        optics = optics,
                        playing = player.isPlaying,
                        modifier = Modifier.staggerIn(i.coerceAtMost(8), 40),
                        onClick = { onTrackClick(track, playlistTracks) }
                    )
                }
            }
        }
    }
}
