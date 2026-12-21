package com.glassplayer.app.ui

import com.glassplayer.app.data.AppLanguage

object Strings {
    fun t(lang: AppLanguage, key: String): String {
        val isEn = lang == AppLanguage.EN
        return when (key) {
            "home" -> if (isEn) "Home" else "خانه"
            "search" -> if (isEn) "Search" else "جستجو"
            "library" -> if (isEn) "Library" else "کتابخانه"
            "settings" -> if (isEn) "Settings" else "تنظیمات"
            "all" -> if (isEn) "All" else "همه"
            "music" -> if (isEn) "Music" else "موسیقی"
            "podcasts" -> if (isEn) "Podcasts" else "پادکست"
            "madeForYou" -> if (isEn) "Made for you" else "ساخته‌شده برای تو"
            "recentlyPlayed" -> if (isEn) "Recently played" else "اخیراً پخش‌شده"
            "popularArtists" -> if (isEn) "Popular artists" else "هنرمندان محبوب"
            "suggestedPodcasts" -> if (isEn) "Suggested podcasts" else "پادکست‌های پیشنهادی"
            "yourLibrary" -> if (isEn) "Your library" else "کتابخانه‌ی تو"
            "playlists" -> if (isEn) "Playlists" else "پلی‌لیست‌ها"
            "artists" -> if (isEn) "Artists" else "هنرمندان"
            "songs" -> if (isEn) "songs" else "آهنگ"
            "playlist" -> if (isEn) "Playlist" else "پلی‌لیست"
            "artist" -> if (isEn) "Artist" else "هنرمند"
            "min" -> if (isEn) "min" else "دقیقه"
            "likedEmpty" -> if (isEn) "You haven't liked any songs yet" else "هنوز آهنگی لایک نکرده‌ای"
            "mode" -> if (isEn) "Appearance (dark / light)" else "حالت نمایش (تیره / روشن)"
            "theme" -> if (isEn) "Accent color" else "رنگ تم"
            "ior" -> if (isEn) "Refraction index" else "ضریب شکست"
            "thk" -> if (isEn) "Glass thickness" else "ضخامت شیشه"
            "dsp" -> if (isEn) "Chromatic dispersion" else "پاشندگی رنگ"
            "note" -> if (isEn) "Refraction shader adapted from HM-dev3/liquid-glass (MIT)." else "شیدر شکست نور از پروژه‌ی HM-dev3/liquid-glass (MIT) گرفته شده."
            "playingFrom" -> if (isEn) "Playing from" else "در حال پخش از"
            "allSongs" -> if (isEn) "All songs" else "همه‌ی آهنگ‌ها"
            "tPod" -> if (isEn) "Podcasts aren't available in this demo" else "پادکست‌ها در این نسخه‌ی نمایشی فعال نیستند"
            "tSoon" -> if (isEn) "This option isn't available in this demo" else "این گزینه در نسخه‌ی نمایشی فعال نیست"
            "searchPh" -> if (isEn) "What do you want to listen to?" else "چی دوست داری بشنوی؟"
            "noResults" -> if (isEn) "No results found" else "نتیجه‌ای پیدا نشد"
            "lang" -> if (isEn) "Language" else "زبان"
            "goodMorning" -> if (isEn) "Good morning" else "صبح بخیر"
            "goodAfternoon" -> if (isEn) "Good afternoon" else "ظهر بخیر"
            "goodEvening" -> if (isEn) "Good evening" else "عصر بخیر"
            "goodNight" -> if (isEn) "Good night" else "شب بخیر"
            else -> key
        }
    }

    fun greeting(lang: AppLanguage): String {
        val h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when {
            h < 5 -> t(lang, "goodNight")
            h < 12 -> t(lang, "goodMorning")
            h < 17 -> t(lang, "goodAfternoon")
            h < 20 -> t(lang, "goodEvening")
            else -> t(lang, "goodNight")
        }
    }

    fun formatTime(sec: Int, isEn: Boolean): String {
        val m = sec / 60
        val s = sec % 60
        return if (isEn) "%d:%02d".format(m, s)
        else {
            val faDigits = "۰۱۲۳۴۵۶۷۸۹"
            fun fa(n: Int) = n.toString().map { faDigits[it - '0'] }.joinToString("")
            "${fa(m)}:${if (s < 10) "۰" else ""}${fa(s)}"
        }
    }

    fun formatMs(ms: Long, isEn: Boolean): String = formatTime((ms / 1000).toInt(), isEn)
}
