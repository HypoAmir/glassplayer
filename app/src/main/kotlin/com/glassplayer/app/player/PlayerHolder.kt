package com.glassplayer.app.player

import android.content.Context

/**
 * Process-wide player so Activity ViewModel and PlaybackService share one ExoPlayer.
 */
object PlayerHolder {
    @Volatile
    private var manager: PlayerManager? = null

    fun get(context: Context): PlayerManager {
        return manager ?: synchronized(this) {
            manager ?: PlayerManager(context.applicationContext).also { manager = it }
        }
    }

    fun release() {
        synchronized(this) {
            manager?.release()
            manager = null
        }
    }
}
