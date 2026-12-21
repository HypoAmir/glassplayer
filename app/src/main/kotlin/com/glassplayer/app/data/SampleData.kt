package com.glassplayer.app.data

/**
 * Static editorial/demo content is intentionally empty.
 * The music library is populated exclusively from the device via MediaStore.
 */
object SampleData {
    val tracks: List<Track> = emptyList()
    val playlists = listOf(
        Playlist(
            id = 0,
            nameFa = "آهنگ‌های لایک‌شده",
            nameEn = "Liked Songs",
            descFa = "آهنگ‌هایی که از موسیقی‌های گوشی پسندیده‌ای",
            descEn = "Songs you liked from your device",
            hue1 = 265f,
            hue2 = 330f,
            trackIds = null
        )
    )
    val artists: List<Artist> = emptyList()
    val categories: List<Category> = emptyList()
    val podcasts: List<Podcast> = emptyList()

    fun playlistTracks(playlistId: Int, liked: Set<Int>): List<Track> = emptyList()
}
