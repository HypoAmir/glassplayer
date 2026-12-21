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
    val recentTracks = tracks.take(8)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            Modifier.fillMaxWidth().staggerIn(0),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                Strings.greeting(language),
                color = LocalTx.current,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                modifier = Modifier.weight(1f)
            )
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                GlassIconButton(
                    icon = Icons.Filled.Settings,
                    onClick = onOpenSettings,
                    optics = optics,
                    isDark = isDark
                )
            }
        }

        // Filters
        Row(Modifier.staggerIn(1), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all", "music", "podcasts").forEachIndexed { i, key ->
                Chip(
                    text = Strings.t(language, key),
                    selected = filter == i,
                    optics = optics,
                    isDark = isDark,
                    onClick = { onFilter(i) }
                )
            }
        }

        if (!hasAudioPermission) {
            Column(
                modifier = Modifier.fillMaxWidth().liquidGlass(optics, 24.dp, isDark).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (isEn) "Allow access to your music" else "برای نمایش موسیقی‌ها اجازه دسترسی بده",
                    color = LocalTx.current, fontWeight = FontWeight.Bold, fontSize = 17.sp
                )
                Text(
                    if (isEn) "GlassPlayer needs audio permission to scan songs stored on this device." else "گلس‌پلیر برای پیدا کردن و پخش آهنگ‌های ذخیره‌شده روی گوشی به مجوز موسیقی نیاز دارد.",
                    color = LocalDim.current, fontSize = 13.sp
                )
                Button(onClick = onRequestAudioPermission) {
                    Text(if (isEn) "Grant permission" else "دادن دسترسی")
                }
            }
        } else if (tracks.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().liquidGlass(optics, 24.dp, isDark).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    if (isEn) "No music found" else "هنوز آهنگی پیدا نشد",
                    color = LocalTx.current, fontWeight = FontWeight.Bold, fontSize = 17.sp
                )
                Text(
                    if (isEn) "Add audio files to your device and refresh the Library." else "فایل‌های موسیقی را در حافظه گوشی قرار بده و دوباره کتابخانه را بررسی کن.",
                    color = LocalDim.current, fontSize = 13.sp
                )
            }
        }

        // Quick tiles (playlists)
        AnimatedVisibility(
            visible = filter != 2,
            enter = fadeIn(tween(300)) + expandVertically(spring(0.85f, Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(180)) + shrinkVertically(tween(280))
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val rows = SampleData.playlists.chunked(2)
                rows.forEachIndexed { ri, row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEachIndexed { ci, pl ->
                            Box(Modifier.weight(1f).staggerIn(2 + ri * 2 + ci)) {
                                PlaylistTile(
                                    name = pl.name(isEn),
                                    hue1 = pl.hue1,
                                    hue2 = pl.hue2,
                                    optics = optics,
                                    isDark = isDark,
                                    selected = player.isPlaying && player.playlistId == pl.id,
                                    onClick = { onOpenPlaylist(pl.id) }
                                )
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Made for you
            if (SampleData.playlists.size > 1) {
            SectionTitle(Strings.t(language, "madeForYou"))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SampleData.playlists.drop(1).forEachIndexed { i, pl ->
                    PlaylistCard(
                        modifier = Modifier.staggerIn(i + 3),
                        name = pl.name(isEn),
                        desc = pl.desc(isEn),
                        hue1 = pl.hue1,
                        hue2 = pl.hue2,
                        optics = optics,
                        isDark = isDark,
                        onClick = { onOpenPlaylist(pl.id) }
                    )
                }
            }

            }

            // Recently played
            if (recentTracks.isNotEmpty()) {
            SectionTitle(Strings.t(language, "recentlyPlayed"))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                recentTracks.forEachIndexed { i, t ->
                    PlaylistCard(
                        modifier = Modifier.staggerIn(i + 4),
                        name = t.title(isEn),
                        desc = t.artist(isEn),
                        hue1 = t.hue1,
                        hue2 = t.hue2,
                        optics = optics,
                        isDark = isDark,
                        onClick = { onPlayTrack(t.id) },
                        artworkUri = t.artworkUri
                    )
                }
            }

            }

            // Popular artists
            if (SampleData.artists.isNotEmpty()) {
            SectionTitle(Strings.t(language, "popularArtists"))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SampleData.artists.forEachIndexed { i, ar ->
                    ArtistDisc(
                        modifier = Modifier.staggerIn(i + 5),
                        name = ar.name(isEn),
                        hue = ar.hue,
                        optics = optics,
                        isDark = isDark,
                        onClick = { onOpenArtist(ar.name(isEn)) }
                    )
                }
            }
            }

          }
        }

        // Podcasts
        AnimatedVisibility(
            visible = filter != 1,
            enter = fadeIn(tween(300)) + expandVertically(spring(0.85f, Spring.StiffnessMediumLow)),
            exit = fadeOut(tween(180)) + shrinkVertically(tween(280))
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (SampleData.podcasts.isNotEmpty()) {
            SectionTitle(Strings.t(language, "suggestedPodcasts"))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SampleData.podcasts.forEachIndexed { i, pd ->
                    PlaylistCard(
                        modifier = Modifier.staggerIn(i + 4),
                        name = pd.name(isEn),
                        desc = pd.host(isEn),
                        hue1 = pd.hue,
                        hue2 = pd.hue + 40f,
                        optics = optics,
                        isDark = isDark,
                        onClick = onPodcast
                    )
                }
            }
            }

          }
        }

        Spacer(Modifier.height(20.dp))
    }
}
