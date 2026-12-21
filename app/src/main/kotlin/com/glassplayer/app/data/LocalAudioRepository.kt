package com.glassplayer.app.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import android.database.Cursor
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

class LocalAudioRepository(private val context: Context) {
    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    fun loadTracks(): List<Track> {
        if (!hasPermission()) return emptyList()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val result = mutableListOf<Track>()
        context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            while (cursor.moveToNext()) {
                val mediaId = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Unknown title"
                val artist = cursor.getString(artistCol)?.takeIf { it.isNotBlank() && it != "<unknown>" }
                    ?: "Unknown artist"
                val duration = (cursor.getLong(durationCol) / 1000L).toInt().coerceAtLeast(0)
                val uri = ContentUris.withAppendedId(collection, mediaId).toString()
                val hue = ((mediaId * 37L) % 360L).toFloat()
                val albumId = cursor.getLong(albumIdCol)
                val artwork = if (albumId > 0L) "content://media/external/audio/albumart/$albumId" else null
                result += Track(
                    id = mediaId.hashCode(),
                    titleFa = title,
                    titleEn = title,
                    artistFa = artist,
                    artistEn = artist,
                    durationSec = duration,
                    hue1 = hue,
                    hue2 = (hue + 55f) % 360f,
                    audioUrl = uri,
                    artworkUri = artwork
                )
            }
        }
        return result
    }
}
