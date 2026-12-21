package com.glassplayer.app.ui.home

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.data.SampleData
import com.glassplayer.app.data.Track
import com.glassplayer.app.player.PlayerUiState
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.components.*
import com.glassplayer.app.ui.glass.liquidGlass

@Composable
fun HomeScreen(
    language: AppLanguage,
    isDark: Boolean,
    optics: GlassOptics,
    filter: Int,
    player: PlayerUiState,
    tracks: List<Track>,
    hasAudioPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onFilter: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlaylist: (Int) -> Unit,
    onPlayTrack: (Int) -> Unit,
    onOpenArtist: (String) -> Unit,
    onPodcast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = language == AppLanguage.EN
    val recentTracks = tracks.take(6)
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth().staggerIn(0), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(Strings.greeting(language), color = LocalTx.current, fontWeight = FontWeight.ExtraBold, fontSize = 27.sp, modifier = Modifier.weight(1f))
            GlassIconButton(icon = Icons.Filled.Settings, onClick = onOpenSettings, optics = optics, isDark = isDark)
        }
        Row(Modifier.fillMaxWidth().staggerIn(1), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all", "music", "podcasts").forEachIndexed { i, key ->
                Chip(text = Strings.t(language, key), selected = filter == i, optics = optics, isDark = isDark, onClick = { onFilter(i) })
            }
        }
        if (!hasAudioPermission) {
            Column(Modifier.fillMaxWidth().liquidGlass(optics, 24.dp, isDark).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isEn) "Connect your music library" else "کتابخانه موسیقی‌ات را وصل کن", color = LocalTx.current, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(if (isEn) "Allow access to find and play audio stored on this device." else "برای پیدا کردن و پخش آهنگ‌های داخل گوشی، دسترسی موسیقی را فعال کن.", color = LocalDim.current, fontSize = 13.sp)
                Button(onClick = onRequestAudioPermission) { Text(if (isEn) "Allow access" else "دادن دسترسی") }
            }
        } else if (tracks.isEmpty() && filter != 2) {
            Column(Modifier.fillMaxWidth().liquidGlass(optics, 24.dp, isDark).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (isEn) "Your music will appear here" else "آهنگ‌هایت اینجا نمایش داده می‌شوند", color = LocalTx.current, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(if (isEn) "No audio files were found on this device." else "هنوز فایل موسیقی‌ای در حافظه گوشی پیدا نشده است.", color = LocalDim.current, fontSize = 13.sp)
            }
        }
        if (filter != 2 && recentTracks.isNotEmpty()) {
            SectionTitle(if (isEn) "Recently played" else "اخیراً پخش‌شده")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recentTracks.chunked(2).forEachIndexed { ri, rowTracks ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        rowTracks.forEachIndexed { ci, track ->
                            Box(Modifier.weight(1f).staggerIn(2 + ri * 2 + ci)) {
                                PlaylistTile(
                                    name = track.title(isEn), hue1 = track.hue1, hue2 = track.hue2,
                                    optics = optics, isDark = isDark,
                                    selected = player.currentTrack?.id == track.id && player.isPlaying,
                                    onClick = { onPlayTrack(track.id) }
                                )
                            }
                        }
                        if (rowTracks.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        if (filter != 2 && recentTracks.isNotEmpty()) {
            SectionTitle(if (isEn) "Your music" else "موسیقی‌های تو")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                tracks.take(12).forEachIndexed { i, track ->
                    PlaylistCard(
                        modifier = Modifier.staggerIn(i + 8), name = track.title(isEn), desc = track.artist(isEn),
                        hue1 = track.hue1, hue2 = track.hue2, optics = optics, isDark = isDark,
                        onClick = { onPlayTrack(track.id) }, artworkUri = track.artworkUri
                    )
                }
            }
        }
        if (filter != 1 && SampleData.podcasts.isNotEmpty()) {
            SectionTitle(Strings.t(language, "suggestedPodcasts"))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SampleData.podcasts.forEach { pd ->
                    PlaylistCard(name = pd.name(isEn), desc = pd.host(isEn), hue1 = pd.hue, hue2 = pd.hue + 40f, optics = optics, isDark = isDark, onClick = onPodcast)
                }
            }
        }
        if (SampleData.artists.isNotEmpty()) {
            SectionTitle(Strings.t(language, "popularArtists"))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SampleData.artists.forEach { artist ->
                    ArtistDisc(name = artist.name(isEn), hue = artist.hue, optics = optics, isDark = isDark, onClick = { onOpenArtist(artist.name(isEn)) })
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
}
