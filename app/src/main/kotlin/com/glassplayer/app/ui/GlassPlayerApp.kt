package com.glassplayer.app.ui

import com.glassplayer.app.ui.theme.LocalAccent
import com.glassplayer.app.ui.theme.LocalDim
import com.glassplayer.app.ui.theme.LocalRail
import com.glassplayer.app.ui.theme.LocalTx
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import com.glassplayer.app.ui.theme.AccentDark
import com.glassplayer.app.ui.theme.AccentLight
import com.glassplayer.app.ui.theme.DimDark
import com.glassplayer.app.ui.theme.DimLight
import com.glassplayer.app.ui.theme.RailDark
import com.glassplayer.app.ui.theme.RailLight
import com.glassplayer.app.ui.theme.TxDark
import com.glassplayer.app.ui.theme.TxLight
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
import com.glassplayer.app.ui.components.rememberArtworkColors
import com.glassplayer.app.ui.components.MiniPlayer
import com.glassplayer.app.ui.glass.liquidGlass
import com.glassplayer.app.ui.home.HomeScreen
import com.glassplayer.app.ui.library.LibraryScreen
import com.glassplayer.app.ui.nowplaying.NowPlayingSheet
import com.glassplayer.app.ui.playlist.PlaylistScreen
import com.glassplayer.app.ui.search.SearchScreen
import com.glassplayer.app.ui.settings.SettingsScreen

@Composable
fun GlassPlayerApp(
    hasAudioPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    vm: AppViewModel = viewModel()
) {
    val ui by vm.ui.collectAsState()
    val player by vm.playerState.collectAsState()
    val tracks by vm.tracks.collectAsState()
    LaunchedEffect(hasAudioPermission) {
        if (hasAudioPermission) vm.refreshLibrary()
    }
    val isEn = ui.language == AppLanguage.EN
    val backdrop = rememberBackdropStore()
    val artworkColors = rememberArtworkColors(
        artworkUri = player.currentTrack?.artworkUri,
        fallbackHue = player.currentTrack?.hue1 ?: ui.accentHue,
        secondFallbackHue = player.currentTrack?.hue2 ?: (ui.accentHue + 42f)
    )
    val playerGlowTop by animateColorAsState(
        targetValue = artworkColors.first.copy(alpha = if (ui.isDark) 0.30f else 0.22f),
        animationSpec = tween(700),
        label = "playerArtworkGlowTop"
    )
    val playerGlowBottom by animateColorAsState(
        targetValue = artworkColors.second.copy(alpha = if (ui.isDark) 0.22f else 0.16f),
        animationSpec = tween(850),
        label = "playerArtworkGlowBottom"
    )

    // Theme colours glide between dark and light instead of snapping.
    val colorSpec = tween<Color>(450)
    val bgColor by animateColorAsState(if (ui.isDark) Color.Black else Color(0xFFF2F3FA), colorSpec, label = "bg")
    val txColor by animateColorAsState(if (ui.isDark) TxDark else TxLight, colorSpec, label = "tx")
    val dimColor by animateColorAsState(if (ui.isDark) DimDark else DimLight, colorSpec, label = "dim")
    val accentColor by animateColorAsState(
        Color.hsl(ui.accentHue, 0.76f, if (ui.isDark) 0.62f else 0.42f),
        colorSpec,
        label = "accent"
    )
    val railColor by animateColorAsState(if (ui.isDark) RailDark else RailLight, colorSpec, label = "rail")

    // The glass refracts this flat backdrop bitmap; keep it in step with the animated colour.
    androidx.compose.runtime.LaunchedEffect(
        bgColor, ui.isDark, ui.accentHue, player.currentTrack?.id,
        player.currentTrack?.hue1, player.currentTrack?.hue2,
        backdrop.screenWidthPx, backdrop.screenHeightPx
    ) {
        if (backdrop.screenWidthPx > 1f) {
            backdrop.paint(
                isDark = ui.isDark,
                accentHue = ui.accentHue,
                track = player.currentTrack,
                title = "",
                bgColor = bgColor.toArgb()
            )
        }
    }

    CompositionLocalProvider(
        LocalBackdrop provides backdrop,
        com.glassplayer.app.ui.theme.LocalTx provides txColor,
        com.glassplayer.app.ui.theme.LocalDim provides dimColor,
        com.glassplayer.app.ui.theme.LocalAccent provides accentColor,
        com.glassplayer.app.ui.theme.LocalRail provides railColor
    ) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(accentColor.copy(alpha = if (ui.isDark) 0.12f else 0.08f), bgColor, bgColor)
                )
            )
            .onSizeChanged { sz ->
                backdrop.ensureSize(sz.width, sz.height)
                backdrop.paint(
                    isDark = ui.isDark,
                    accentHue = ui.accentHue,
                    track = player.currentTrack,
                    title = "",
                    bgColor = bgColor.toArgb()
                )
            }
    ) {
        // Main content: stays composed under the player sheet so it can recede (depth effect)
        val sheetDepth by animateFloatAsState(
            targetValue = if (ui.showNowPlaying) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
            label = "sheetDepth"
        )
        val rtl = LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
        val screenKey = when {
            ui.showSettings -> 100
            ui.selectedPlaylistId != null -> 200 + ui.selectedPlaylistId!!
            else -> ui.currentTab
        }
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .graphicsLayer {
                    val k = 1f - 0.08f * sheetDepth
                    scaleX = k
                    scaleY = k
                    alpha = 1f - 0.6f * sheetDepth
                }
        ) {
            Box(Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = screenKey,
                    transitionSpec = { screenTransition(initialState, targetState, rtl) },
                    label = "screen"
                ) { key ->
                    when {
                        key == 100 -> SettingsScreen(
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
                        key >= 200 -> {
                            val pl = SampleData.playlists[key - 200]
                            PlaylistScreen(
                                playlist = pl,
                                language = ui.language,
                                isDark = ui.isDark,
                                optics = ui.optics,
                                player = player,
                                tracks = tracks,
                                onBack = vm::closePlaylist,
                                onPlay = { vm.playPlaylist(pl) },
                                onShuffle = vm::toggleShuffle,
                                onTrackClick = { track, list ->
                                    vm.playTrack(track, list, pl.id)
                                }
                            )
                        }
                        key == 0 -> HomeScreen(
                            language = ui.language,
                            isDark = ui.isDark,
                            optics = ui.optics,
                            filter = ui.filterHome,
                            player = player,
                            tracks = tracks,
                            hasAudioPermission = hasAudioPermission,
                            onRequestAudioPermission = onRequestAudioPermission,
                            onFilter = vm::setHomeFilter,
                            onOpenSettings = vm::openSettings,
                            onOpenPlaylist = vm::openPlaylist,
                            onPlayTrack = { id ->
                                tracks.firstOrNull { it.id == id }?.let { vm.playTrack(it, tracks, -1) }
                            },
                            onOpenArtist = { name ->
                                vm.selectTab(1)
                                vm.setSearchQuery(name)
                            },
                            onPodcast = {
                                vm.showToast(Strings.t(ui.language, "tPod"))
                            }
                        )
                        key == 1 -> SearchScreen(
                            language = ui.language,
                            isDark = ui.isDark,
                            optics = ui.optics,
                            query = ui.searchQuery,
                            results = vm.searchResults(),
                            currentTrackId = player.currentTrack?.id,
                            isPlaying = player.isPlaying,
                            onQueryChange = vm::setSearchQuery,
                            onClear = { vm.setSearchQuery("") },
                            onTrackClick = { track, list ->
                                vm.playTrack(track, list, -1)
                            },
                            onCategory = { id ->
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
            }

            // Mini player rises in with a spring the first time a track starts
            AnimatedVisibility(
                visible = player.currentTrack != null && !ui.showSettings,
                enter = slideInVertically(spring(0.7f, Spring.StiffnessLow)) { it } +
                    fadeIn(tween(250)) + scaleIn(spring(0.7f, Spring.StiffnessLow), initialScale = 0.88f),
                exit = slideOutVertically(tween(260)) { it } + fadeOut(tween(200))
            ) {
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

            // Bottom nav slides away on detail screens
            AnimatedVisibility(
                visible = !ui.showSettings && ui.selectedPlaylistId == null,
                enter = slideInVertically(spring(0.75f, Spring.StiffnessMediumLow)) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(tween(240)) { it } + fadeOut(tween(160))
            ) {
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

        // Now playing sheet: springs up over the receding app
        AnimatedVisibility(
            visible = ui.showNowPlaying,
            enter = slideInVertically(spring(0.82f, Spring.StiffnessLow)) { it } +
                fadeIn(tween(200)) + scaleIn(spring(0.9f, Spring.StiffnessLow), initialScale = 0.92f),
            exit = slideOutVertically(tween(320)) { it } + fadeOut(tween(220)) +
                scaleOut(tween(320), targetScale = 0.94f)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                playerGlowTop,
                                playerGlowBottom,
                                bgColor
                            )
                        )
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .pointerInput(Unit) {}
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

        // Toast pops with a bouncy scale
        val lastToast = remember { arrayOfNulls<String>(1) }
        ui.toast?.let { lastToast[0] = it }
        AnimatedVisibility(
            visible = ui.toast != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 180.dp),
            enter = slideInVertically(spring(0.55f, Spring.StiffnessMedium)) { it } +
                fadeIn(tween(150)) + scaleIn(spring(0.5f, Spring.StiffnessMedium), initialScale = 0.6f),
            exit = fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.85f)
        ) {
            Box(
                Modifier
                    .liquidGlass(ui.optics, 30.dp, ui.isDark, type = 1f, veil = 0f)
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(lastToast[0] ?: "", color = LocalTx.current, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }

    // Back handling
    BackHandler(enabled = ui.showNowPlaying) { vm.closeNowPlaying() }
    BackHandler(enabled = ui.showSettings) { vm.closeSettings() }
    BackHandler(enabled = ui.selectedPlaylistId != null) { vm.closePlaylist() }
    } // CompositionLocalProvider
}

private fun AnimatedContentTransitionScope<Int>.screenTransition(a: Int, b: Int, rtl: Boolean): ContentTransform {
    return when {
        b >= 100 && a < 100 ->
            (fadeIn(tween(300, 80)) +
                scaleIn(spring(0.8f, Spring.StiffnessMediumLow), initialScale = 0.9f) +
                slideInVertically(spring(0.85f, Spring.StiffnessMediumLow)) { it / 10 }) togetherWith
                (fadeOut(tween(180)) + scaleOut(tween(300), targetScale = 0.94f))
        b < 100 && a >= 100 ->
            (fadeIn(tween(300, 60)) + scaleIn(tween(360), initialScale = 1.07f)) togetherWith
                (fadeOut(tween(200)) + scaleOut(tween(320), targetScale = 0.88f) +
                    slideOutVertically(tween(320)) { it / 10 })
        b >= 100 ->
            (fadeIn(tween(260, 60)) + scaleIn(tween(300), initialScale = 0.94f)) togetherWith
                (fadeOut(tween(160)) + scaleOut(tween(260), targetScale = 1.04f))
        else -> {
            val dir = (if (b > a) 1 else -1) * (if (rtl) -1 else 1)
            (slideInHorizontally(spring(0.85f, Spring.StiffnessLow)) { (it * 0.35f).toInt() * dir } +
                fadeIn(tween(280, 60)) + scaleIn(tween(320), initialScale = 0.93f)) togetherWith
                (slideOutHorizontally(tween(320)) { -(it * 0.25f).toInt() * dir } +
                    fadeOut(tween(160)) + scaleOut(tween(320), targetScale = 0.93f))
        }
    }.using(SizeTransform(clip = false))
}
