package com.glassplayer.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glassplayer.app.data.AppLanguage
import com.glassplayer.app.data.GlassOptics
import com.glassplayer.app.data.LocalAudioRepository
import com.glassplayer.app.data.Playlist
import com.glassplayer.app.data.SampleData
import com.glassplayer.app.data.Track
import com.glassplayer.app.player.PlayerHolder
import com.glassplayer.app.player.PlayerManager
import com.glassplayer.app.player.PlayerUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AppUiState(
    val language: AppLanguage = AppLanguage.FA,
    val isDark: Boolean = true,
    val accentHue: Float = 265f,
    val optics: GlassOptics = GlassOptics(),
    val currentTab: Int = 0, // 0 home, 1 search, 2 library
    val showSettings: Boolean = false,
    val selectedPlaylistId: Int? = null,
    val showNowPlaying: Boolean = false,
    val showQueue: Boolean = false,
    val filterHome: Int = 0, // 0 all, 1 music, 2 podcasts
    val filterLibrary: Int = 0, // 0 playlists, 1 artists
    val searchQuery: String = "",
    val toast: String? = null
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val playerManager = PlayerHolder.get(app)
    private val audioRepository = LocalAudioRepository(app)
    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    val playerState: StateFlow<PlayerUiState> = playerManager.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerUiState())

    private val _ui = MutableStateFlow(AppUiState())
    val ui: StateFlow<AppUiState> = _ui.asStateFlow()

    private var positionJob: Job? = null

    init {
        refreshLibrary()
        // Keep position updated while playing
        viewModelScope.launch {
            playerManager.state.collect { ps ->
                if (ps.isPlaying) {
                    if (positionJob?.isActive != true) {
                        positionJob = viewModelScope.launch {
                            while (isActive) {
                                playerManager.updatePosition()
                                delay(250)
                            }
                        }
                    }
                } else {
                    positionJob?.cancel()
                    playerManager.updatePosition()
                }
            }
        }
    }

    fun refreshLibrary() {\n        viewModelScope.launch { _tracks.value = audioRepository.loadTracks() }\n    }\n\n    fun isEn() = _ui.value.language == AppLanguage.EN

    fun setLanguage(lang: AppLanguage) {
        _ui.update { it.copy(language = lang) }
    }

    fun setDark(dark: Boolean) {
        _ui.update { it.copy(isDark = dark) }
    }

    fun setAccent(hue: Float) {
        _ui.update { it.copy(accentHue = hue) }
    }

    fun updateOptics(optics: GlassOptics) {
        _ui.update { it.copy(optics = optics) }
    }

    fun selectTab(tab: Int) {
        _ui.update { it.copy(currentTab = tab, showSettings = false, selectedPlaylistId = null) }
    }

    fun openSettings() {
        _ui.update { it.copy(showSettings = true) }
    }

    fun closeSettings() {
        _ui.update { it.copy(showSettings = false) }
    }

    fun openPlaylist(id: Int) {
        _ui.update { it.copy(selectedPlaylistId = id, showSettings = false) }
    }

    fun closePlaylist() {
        _ui.update { it.copy(selectedPlaylistId = null) }
    }

    fun openNowPlaying() {
        _ui.update { it.copy(showNowPlaying = true) }
    }

    fun closeNowPlaying() {
        _ui.update { it.copy(showNowPlaying = false, showQueue = false) }
    }

    fun toggleQueue() {
        _ui.update { it.copy(showQueue = !it.showQueue) }
    }

    fun setHomeFilter(f: Int) {
        _ui.update { it.copy(filterHome = f) }
    }

    fun setLibraryFilter(f: Int) {
        _ui.update { it.copy(filterLibrary = f) }
    }

    fun setSearchQuery(q: String) {
        _ui.update { it.copy(searchQuery = q) }
    }

    fun showToast(msg: String) {
        viewModelScope.launch {
            _ui.update { it.copy(toast = msg) }
            delay(1800)
            _ui.update { it.copy(toast = null) }
        }
    }

    // Player actions
    fun playTrack(track: Track, fromList: List<Track> = listOf(track), playlistId: Int = -1) {
        val idx = fromList.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playerManager.playQueue(fromList, idx, playlistId)
    }

    fun playPlaylist(playlist: Playlist) {
        val liked = playerState.value.liked
        val allTracks = _tracks.value\n        val tracks = if (playlist.trackIds == null) allTracks.filter { it.id in liked }\n            else playlist.trackIds.mapNotNull { allTracks.getOrNull(it) }
        if (tracks.isEmpty()) {
            showToast(if (isEn()) "You haven't liked any songs yet" else "هنوز آهنگی لایک نکرده‌ای")
            return
        }
        val start = if (playerState.value.shuffle) tracks.indices.random() else 0
        playerManager.playQueue(tracks, start, playlist.id)
    }

    fun togglePlayPause() = playerManager.togglePlayPause()
    fun next() = playerManager.next()
    fun previous() = playerManager.previous()
    fun seekTo(ms: Long) = playerManager.seekTo(ms)
    fun toggleShuffle() = playerManager.toggleShuffle()
    fun cycleRepeat() = playerManager.cycleRepeat()
    fun toggleLike(id: Int) = playerManager.toggleLike(id)

    fun searchResults(): List<Track> {
        val q = _ui.value.searchQuery.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return _tracks.value.filter {
            it.titleFa.contains(q, true) || it.titleEn.contains(q, true) ||
                    it.artistFa.contains(q, true) || it.artistEn.contains(q, true)
        }
    }

    override fun onCleared() {
        super.onCleared()
        positionJob?.cancel()
        
    }
}
