package com.glassplayer.app.player

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.glassplayer.app.MainActivity
import com.glassplayer.app.data.RepeatMode
import com.glassplayer.app.data.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PlayerManager(private val context: Context) {

    private val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        playWhenReady = false
        repeatMode = Player.REPEAT_MODE_OFF
    }

    private var mediaSession: MediaSession? = null

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var queue: List<Track> = emptyList()
    private var playlistId: Int = -1
    private val mainHandler = Handler(Looper.getMainLooper())

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            ensureService(isPlaying)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                when (_state.value.repeat) {
                    RepeatMode.ONE -> {
                        player.seekTo(0)
                        player.play()
                    }
                    else -> next()
                }
            }
            updatePosition()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val idx = player.currentMediaItemIndex
            if (idx in queue.indices) {
                _state.update {
                    it.copy(
                        currentTrack = queue[idx],
                        currentIndex = idx
                    )
                }
            }
        }
    }

    init {
        player.addListener(listener)
        val sessionActivity = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        mediaSession = MediaSession.Builder(context, player)
            .setSessionActivity(sessionActivity)
            .build()
    }

    private fun ensureService(playing: Boolean) {
        if (playing) {
            val intent = Intent(context, PlaybackService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0, plId: Int = -1) {
        if (tracks.isEmpty()) return
        queue = tracks
        playlistId = plId
        val items = tracks.map { t ->
            MediaItem.Builder()
                .setUri(t.audioUrl)
                .setMediaId(t.id.toString())
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.titleFa)
                        .setArtist(t.artistFa)
                        .build()
                )
                .build()
        }
        player.setMediaItems(items, startIndex, 0L)
        player.prepare()
        player.play()
        _state.update {
            it.copy(
                currentTrack = tracks[startIndex],
                currentIndex = startIndex,
                queue = tracks,
                playlistId = plId,
                isPlaying = true
            )
        }
        ensureService(true)
    }

    fun togglePlayPause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun next() {
        if (queue.isEmpty()) return
        if (_state.value.shuffle && queue.size > 1) {
            var nextIdx: Int
            do {
                nextIdx = (0 until queue.size).random()
            } while (nextIdx == player.currentMediaItemIndex && queue.size > 1)
            player.seekTo(nextIdx, 0L)
        } else {
            if (player.hasNextMediaItem()) {
                player.seekToNextMediaItem()
            } else if (_state.value.repeat == RepeatMode.ALL) {
                player.seekTo(0, 0L)
            } else {
                player.pause()
                return
            }
        }
        player.play()
    }

    fun previous() {
        if (player.currentPosition > 3000) {
            player.seekTo(0)
        } else if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
            player.play()
        } else {
            player.seekTo(0)
        }
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
        _state.update { it.copy(positionMs = positionMs) }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffle = !it.shuffle) }
    }

    fun cycleRepeat() {
        val next = when (_state.value.repeat) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        player.repeatMode = when (next) {
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
        }
        _state.update { it.copy(repeat = next) }
    }

    fun toggleLike(trackId: Int) {
        _state.update {
            val newLiked = if (trackId in it.liked) it.liked - trackId else it.liked + trackId
            it.copy(liked = newLiked)
        }
    }

    fun updatePosition() {
        mainHandler.post {
            _state.update {
                it.copy(
                    positionMs = player.currentPosition.coerceAtLeast(0),
                    durationMs = player.duration.coerceAtLeast(0)
                )
            }
        }
    }

    fun release() {
        player.removeListener(listener)
        mediaSession?.run {
            release()
            mediaSession = null
        }
        player.release()
    }
}

data class PlayerUiState(
    val currentTrack: Track? = null,
    val currentIndex: Int = 0,
    val queue: List<Track> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeat: RepeatMode = RepeatMode.OFF,
    val playlistId: Int = -1,
    val liked: Set<Int> = setOf(2, 5, 7)
)
