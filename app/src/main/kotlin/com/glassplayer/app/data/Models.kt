package com.glassplayer.app.data

data class Track(
    val id: Int,
    val titleFa: String,
    val titleEn: String,
    val artistFa: String,
    val artistEn: String,
    val durationSec: Int,
    val hue1: Float,
    val hue2: Float,
    val audioUrl: String,
    val artworkUri: String? = null
) {
    fun title(isEn: Boolean) = if (isEn) titleEn else titleFa
    fun artist(isEn: Boolean) = if (isEn) artistEn else artistFa
}

data class Playlist(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val descFa: String,
    val descEn: String,
    val hue1: Float,
    val hue2: Float,
    val trackIds: List<Int>? // null = liked songs
) {
    fun name(isEn: Boolean) = if (isEn) nameEn else nameFa
    fun desc(isEn: Boolean) = if (isEn) descEn else descFa
}

data class Artist(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val hue: Float
) {
    fun name(isEn: Boolean) = if (isEn) nameEn else nameFa
}

data class Category(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val hue: Float
) {
    fun name(isEn: Boolean) = if (isEn) nameEn else nameFa
}

data class Podcast(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val hostFa: String,
    val hostEn: String,
    val hue: Float
) {
    fun name(isEn: Boolean) = if (isEn) nameEn else nameFa
    fun host(isEn: Boolean) = if (isEn) hostEn else hostFa
}

enum class AppLanguage { FA, EN }
enum class RepeatMode { OFF, ALL, ONE }

data class GlassOptics(
    val ior: Float = 1.55f,          // refraction index
    val thickness: Float = 24f,      // glass thickness
    val dispersion: Float = 0.55f,   // chromatic dispersion
    val bevel: Float = 0.90f,
    val frost: Float = 0.11f,
    val caustic: Float = 1.15f,
    val lensZoom: Float = 1.22f,
    val tintDensity: Float = 0.04f,
    val specular: Float = 0.36f,
    val fresnel: Float = 0.38f,
    val edgeBorder: Float = 0.30f,
    val liquidMotion: Float = 0.45f,
    val radiusMode: Float = 0.35f,
    val lightAzimuth: Float = 300f,
    val lightElevation: Float = 35f
)

data class PlayerState(
    val currentIndex: Int = 0,
    val queue: List<Int> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeat: RepeatMode = RepeatMode.OFF,
    val playlistId: Int = -1, // -1 = all songs / search
    val liked: Set<Int> = setOf(2, 5, 7)
)
