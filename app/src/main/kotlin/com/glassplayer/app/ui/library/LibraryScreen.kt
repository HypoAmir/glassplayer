package com.glassplayer.app.ui.library

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.glassplayer.app.ui.components.bouncyClick
import com.glassplayer.app.ui.components.staggerIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.data.SampleData
import com.glassplayer.app.player.PlayerUiState
import com.glassplayer.app.ui.Strings
import com.glassplayer.app.ui.components.Chip
import com.glassplayer.app.ui.components.CoverArt
import com.glassplayer.app.ui.glass.liquidGlass

@Composable
fun LibraryScreen(
    language: AppLanguage,
    isDark: Boolean,
    optics: GlassOptics,
    filter: Int,
    player: PlayerUiState,
    onFilter: (Int) -> Unit,
    onOpenPlaylist: (Int) -> Unit,
    onOpenArtist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = language == AppLanguage.EN

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            Strings.t(language, "yourLibrary"),
            color = LocalTx.current,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            modifier = Modifier.staggerIn(0)
        )

        Row(Modifier.staggerIn(1), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(
                text = Strings.t(language, "playlists"),
                selected = filter == 0,
                optics = optics,
                isDark = isDark,
                onClick = { onFilter(0) }
            )
            Chip(
                text = Strings.t(language, "artists"),
                selected = filter == 1,
                optics = optics,
                isDark = isDark,
                onClick = { onFilter(1) }
            )
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            if (filter == 0) {
                itemsIndexed(SampleData.playlists) { i, pl ->
                    val count = if (pl.trackIds == null) player.liked.size
                    else pl.trackIds.size
                    Row(
                        modifier = Modifier
                            .staggerIn(i.coerceAtMost(8))
                            .fillMaxWidth()
                            .bouncyClick { onOpenPlaylist(pl.id) }
                            .liquidGlass(optics, 18.dp, isDark)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CoverArt(pl.hue1, pl.hue2, 46.dp, rounded = 12.dp)
                        Column(Modifier.weight(1f)) {
                            Text(
                                pl.name(isEn),
                                color = LocalTx.current,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${Strings.t(language, "playlist")} • $count ${Strings.t(language, "songs")}",
                                color = LocalDim.current,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(SampleData.artists) { i, ar ->
                    Row(
                        modifier = Modifier
                            .staggerIn(i.coerceAtMost(8))
                            .fillMaxWidth()
                            .bouncyClick { onOpenArtist(ar.name(isEn)) }
                            .liquidGlass(optics, 18.dp, isDark)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CoverArt(ar.hue, ar.hue + 50f, 46.dp, rounded = 12.dp)
                        Column(Modifier.weight(1f)) {
                            Text(
                                ar.name(isEn),
                                color = LocalTx.current,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                Strings.t(language, "artist"),
                                color = LocalDim.current,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
