package com.glassplayer.app.data

object SampleData {

    // Real royalty-free demo tracks (SoundHelix)
    private val demoUrls = listOf(
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-13.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3",
        "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-16.mp3"
    )

    val tracks = listOf(
        Track(0, "شب‌های تهران", "Tehran Nights", "آرش نوری", "Arash Nouri", 222, 280f, 330f, demoUrls[0]),
        Track(1, "موج آبی", "Blue Wave", "سارا مهر", "Sara Mehr", 198, 195f, 250f, demoUrls[1]),
        Track(2, "خاک و باران", "Dust and Rain", "کاوه رادمان", "Kaveh Radman", 251, 20f, 50f, demoUrls[2]),
        Track(3, "نیمه‌شب", "Midnight", "لیلا آریا", "Leila Aria", 187, 150f, 200f, demoUrls[3]),
        Track(4, "پشت پنجره", "Behind the Window", "نیما فرخ", "Nima Farokh", 236, 300f, 15f, demoUrls[4]),
        Track(5, "دریا در سکوت", "Silent Sea", "هستی راد", "Hasti Rad", 205, 170f, 215f, demoUrls[5]),
        Track(6, "رقص نور", "Dance of Light", "آرش نوری", "Arash Nouri", 214, 40f, 330f, demoUrls[6]),
        Track(7, "کوچه‌ی بی‌نام", "Nameless Alley", "کاوه رادمان", "Kaveh Radman", 243, 250f, 300f, demoUrls[7]),
        Track(8, "آسمان آخر", "Last Sky", "سارا مهر", "Sara Mehr", 192, 210f, 180f, demoUrls[8]),
        Track(9, "بوی نان", "Smell of Bread", "نیما فرخ", "Nima Farokh", 228, 35f, 12f, demoUrls[9]),
        Track(10, "ستاره‌ها", "Stars", "لیلا آریا", "Leila Aria", 201, 260f, 200f, demoUrls[10]),
        Track(11, "قدم‌های آهسته", "Slow Steps", "هستی راد", "Hasti Rad", 219, 120f, 170f, demoUrls[11])
    )

    val playlists = listOf(
        Playlist(0, "آهنگ‌های لایک‌شده", "Liked Songs", "همه‌ی آهنگ‌هایی که دوست داری", "All the songs you love", 265f, 330f, null),
        Playlist(1, "میکس روزانه ۱", "Daily Mix 1", "آرش نوری، کاوه رادمان و بیشتر", "Arash Nouri, Kaveh Radman and more", 200f, 300f, listOf(0, 4, 9, 6, 2)),
        Playlist(2, "شب‌نشینی", "Late Night", "برای ساعت‌های آخر شب", "For the small hours", 260f, 200f, listOf(3, 10, 1, 5)),
        Playlist(3, "آرامش دریا", "Ocean Calm", "موج، باد و سکوت", "Waves, wind and silence", 195f, 250f, listOf(1, 5, 8, 11)),
        Playlist(4, "پاپ فارسی", "Persian Pop", "پرشنونده‌ترین‌های این هفته", "This week's most played", 320f, 40f, listOf(0, 6, 2, 7, 9)),
        Playlist(5, "تازه‌ها", "New Releases", "تازه‌ترین انتشارها", "Fresh drops", 150f, 20f, listOf(10, 11, 7, 8))
    )

    val artists = listOf(
        Artist(0, "آرش نوری", "Arash Nouri", 280f),
        Artist(1, "سارا مهر", "Sara Mehr", 195f),
        Artist(2, "کاوه رادمان", "Kaveh Radman", 20f),
        Artist(3, "لیلا آریا", "Leila Aria", 150f),
        Artist(4, "نیما فرخ", "Nima Farokh", 300f),
        Artist(5, "هستی راد", "Hasti Rad", 170f)
    )

    val categories = listOf(
        Category(0, "پاپ", "Pop", 300f),
        Category(1, "راک", "Rock", 15f),
        Category(2, "آرام", "Chill", 200f),
        Category(3, "شاد", "Upbeat", 45f),
        Category(4, "سنتی", "Traditional", 30f),
        Category(5, "رپ", "Rap", 265f),
        Category(6, "جاز", "Jazz", 150f),
        Category(7, "کلاسیک", "Classical", 340f)
    )

    val podcasts = listOf(
        Podcast(0, "گفت‌وگوی نیمه‌شب", "Midnight Talks", "با مریم صادقی", "with Maryam Sadeghi", 260f),
        Podcast(1, "تاریخ بی‌پرده", "Unfiltered History", "با رضا کیانی", "with Reza Kiani", 30f),
        Podcast(2, "فنجان چای", "Cup of Tea", "با سپهر و دوستان", "with Sepehr and friends", 20f),
        Podcast(3, "ذهن آرام", "Calm Mind", "با نرگس همتی", "with Narges Hemmati", 180f)
    )

    fun playlistTracks(playlistId: Int, liked: Set<Int>): List<Track> {
        val pl = playlists.getOrNull(playlistId) ?: return emptyList()
        val ids = pl.trackIds ?: liked.toList()
        return ids.mapNotNull { id -> tracks.getOrNull(id) }
    }
}
