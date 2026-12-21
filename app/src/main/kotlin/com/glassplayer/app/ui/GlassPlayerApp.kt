package com.glassplayer.app.ui

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.glassplayer.app.ui.glass.LocalBackdrop
import com.glassplayer.app.ui.glass.rememberBackdropStore
import androidx.lifecycle.viewmodel.compose.viewModel
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.SampleData
import com.glassplayer.app.ui.components.BottomNav
import com.glassplayer.app.ui.components.MiniPlayer
import com.glassplayer.app.ui.glass.liquidGlass
import com.glassplayer.app.ui.home.HomeScreen
import com.glassplayer.app.ui.library.LibraryScreen
import com.glassplayer.app.ui.nowplaying.NowPlayingSheet
import com.glassplayer.app.ui.playlist.PlaylistScreen
import com.glassplayer.app.ui.search.SearchScreen
import com.glassplayer.app.ui.settings.SettingsScreen

@Composable
fun GlassPlayerApp(vm: AppViewModel = viewModel()) {
    val ui by vm.ui.collectAsState()
    val player by vm.playerState.collectAsState()
    val isEn = ui.language == AppLanguage.EN
    val backdrop = rememberBackdropStore()

    // Keep real backdrop bitmap in sync (like web paintBg)
    val title = player.currentTrack?.title(isEn) ?: ""
    androidx.compose.runtime.LaunchedEffect(
        ui.isDark, ui.accentHue, player.currentTrack?.id, title, backdrop.screenWidthPx, backdrop.screenHeightPx
    ) {
        if (backdrop.screenWidthPx > 1f) {
            backdrop.paint(
                isDark = ui.isDark,
                accentHue = ui.accentHue,
                track = player.currentTrack,
                title = title
            )
        }
    }

    // Fallback solid gradient while bitmap warms up
    val bgHue = player.currentTrack?.hue1 ?: ui.accentHue
    val bgBrush = if (ui.isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.hsl(bgHue % 360f, 0.55f, 0.09f),
                Color.hsl(ui.accentHue % 360f, 0.50f, 0.04f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.hsl(bgHue % 360f, 0.70f, 0.88f),
                Color.hsl(ui.accentHue % 360f, 0.60f, 0.94f)
            )
        )
    }

    CompositionLocalProvider(
        LocalBackdrop provides backdrop,
        com.glassplayer.app.ui.theme.LocalTx provides (if (ui.isDark) com.glassplayer.app.ui.theme.TxDark else com.glassplayer.app.ui.theme.TxLight),
        com.glassplayer.app.ui.theme.LocalDim provides (if (ui.isDark) com.glassplayer.app.ui.theme.DimDark else com.glassplayer.app.ui.theme.DimLight),
        com.glassplayer.app.ui.theme.LocalAccent provides (if (ui.isDark) com.glassplayer.app.ui.theme.AccentDark else com.glassplayer.app.ui.theme.AccentLight),
        com.glassplayer.app.ui.theme.LocalRail provides (if (ui.isDark) com.glassplayer.app.ui.theme.RailDark else com.glassplayer.app.ui.theme.RailLight)
    ) {
    Box(
        Modifier
            .fillMaxSize()
            .background(bgBrush)
            .onSizeChanged { sz ->
                backdrop.ensureSize(sz.width, sz.height)
                backdrop.paint(
                    isDark = ui.isDark,
                    accentHue = ui.accentHue,
                    track = player.currentTrack,
                    title = title
                )
            }
    ) {
        // Visible backdrop layer (same bitmap the glass refracts) — mirrors web #bg canvas
        val bmp = backdrop.bitmap
        if (bmp != null && !bmp.isRecycled) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }

        // Main content
        if (!ui.showNowPlaying) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                Box(Modifier.weight(1f)) {
                    when {
                        ui.showSettings -> SettingsScreen(
                            language = ui.language,
                            isDark = ui.isDark,
                            accentHue = ui.accentHue,
                            optics = ui.optics,
                            onBack = vm::closeSettings,
                            onLanguage = vm::setLanguage,
                            onDark = vm::setDark,
                            onAccent = vm::setAccent,
                            onOptics = vm::updateOptics
                        )
                        ui.selectedPlaylistId != null -> {
                            val pl = SampleData.playlists[ui.selectedPlaylistId!!]
                            PlaylistScreen(
                                playlist = pl,
                                language = ui.language,
                                isDark = ui.isDark,
                                optics = ui.optics,
                                player = player,
                                onBack = vm::closePlaylist,
                                onPlay = { vm.playPlaylist(pl) },
                                onShuffle = vm::toggleShuffle,
                                onTrackClick = { track, list ->
                                    vm.playTrack(track, list, pl.id)
                                }
                            )
                        }
                        ui.currentTab == 0 -> HomeScreen(
                            language = ui.language,
                            isDark = ui.isDark,
                            optics = ui.optics,
                            filter = ui.filterHome,
                            player = player,
                            onFilter = vm::setHomeFilter,
                            onOpenSettings = vm::openSettings,
                            onToggleDark = vm::setDark,
                            onOpenPlaylist = vm::openPlaylist,
                            onPlayTrack = { id ->
                                val t = SampleData.tracks[id]
                                vm.playTrack(t, SampleData.tracks, -1)
                            },
                            onOpenArtist = { name ->
                                vm.selectTab(1)
                                vm.setSearchQuery(name)
                            },
                            onPodcast = {
                                vm.showToast(Strings.t(ui.language, "tPod"))
                            }
                        )
                        ui.currentTab == 1 -> SearchScreen(
                            language = ui.language,
                            isDark = ui.isDark,
                            optics = ui.optics,
                            query = ui.searchQuery,
                            results = vm.searchResults(),
                            currentTrackId = player.currentTrack?.id,
                            onQueryChange = vm::setSearchQuery,
                            onClear = { vm.setSearchQuery("") },
                            onTrackClick = { track, list ->
                                vm.playTrack(track, list, -1)
                            },
                            onCategory = { id ->
                                // open a related playlist
                                val plId = 1 + (id % 5)
                                vm.openPlaylist(plId)
                            }
                        )
                        else -> LibraryScreen(
                            language = ui.language,
                            isDark = ui.isDark,
                            optics = ui.optics,
                            filter = ui.filterLibrary,
                            player = player,
                            onFilter = vm::setLibraryFilter,
                            onOpenPlaylist = vm::openPlaylist,
                            onOpenArtist = { name ->
                                vm.selectTab(1)
                                vm.setSearchQuery(name)
                            }
                        )
                    }
                }

                // Mini player
                if (player.currentTrack != null && !ui.showSettings) {
                    MiniPlayer(
                        player = player,
                        isEn = isEn,
                        isDark = ui.isDark,
                        optics = ui.optics,
                        onOpen = vm::openNowPlaying,
                        onPlayPause = vm::togglePlayPause,
                        onLike = { player.currentTrack?.id?.let(vm::toggleLike) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // Bottom nav
                if (!ui.showSettings && ui.selectedPlaylistId == null) {
                    BottomNav(
                        currentTab = ui.currentTab,
                        language = ui.language,
                        isDark = ui.isDark,
                        optics = ui.optics,
                        onTabSelected = vm::selectTab,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Now playing full sheet
        AnimatedVisibility(
            visible = ui.showNowPlaying,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(bgBrush)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                NowPlayingSheet(
                    player = player,
                    language = ui.language,
                    isDark = ui.isDark,
                    optics = ui.optics,
                    showQueue = ui.showQueue,
                    onClose = vm::closeNowPlaying,
                    onToggleQueue = vm::toggleQueue,
                    onPlayPause = vm::togglePlayPause,
                    onNext = vm::next,
                    onPrev = vm::previous,
                    onShuffle = vm::toggleShuffle,
                    onRepeat = vm::cycleRepeat,
                    onLike = { player.currentTrack?.id?.let(vm::toggleLike) },
                    onSeek = vm::seekTo,
                    onTrackInQueue = { idx ->
                        player.queue.getOrNull(idx)?.let { t ->
                            vm.playTrack(t, player.queue, player.playlistId)
                        }
                    },
                    onSoon = { vm.showToast(Strings.t(ui.language, "tSoon")) }
                )
            }
        }

        // Toast
        ui.toast?.let { msg ->
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 180.dp)
                    .liquidGlass(ui.optics, 30.dp, ui.isDark)
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(msg, color = LocalTx.current, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }

    // Back handling
    BackHandler(enabled = ui.showNowPlaying) { vm.closeNowPlaying() }
    BackHandler(enabled = ui.showSettings) { vm.closeSettings() }
    BackHandler(enabled = ui.selectedPlaylistId != null) { vm.closePlaylist() }
    } // CompositionLocalProvider
}
