package com.manwha.launcher.data

/**
 * On-device "smart suggestions" for the home screen (the concept behind the
 * "Smart AI home screen" claim audited in AUDIT.md addendum — the repo that
 * claimed it contains no code, so this is a deterministic, offline
 * time-of-day heuristic instead of any cloud AI).
 *
 * Nothing leaves the device. No usage-stats permission is requested:
 * suggestions are chosen purely from installed-app package names + local time.
 */
fun smartSuggestions(apps: List<LauncherApp>, hourOfDay: Int): List<LauncherApp> {
    if (apps.isEmpty()) return emptyList()

    fun firstByKeywords(vararg keywords: String, exclude: MutableSet<String>): LauncherApp? {
        val found = apps.firstOrNull { app ->
            app.flat !in exclude && keywords.any { keyword ->
                app.packageName.contains(keyword, ignoreCase = true)
            }
        }
        if (found != null) exclude.add(found.flat)
        return found
    }

    val excluded = HashSet<String>()
    val picked = mutableListOf<LauncherApp>()

    fun add(vararg keywords: String) {
        firstByKeywords(*keywords, exclude = excluded)?.let { picked.add(it) }
    }

    when (hourOfDay) {
        in 5..10 -> {
            // Morning: time, schedule, messages, weather/news
            add("deskclock", "clock", "alarm")
            add("calendar", "agenda")
            add("whatsapp", "messaging", "telegram")
            add("weather", "news")
        }
        in 11..14 -> {
            // Midday: camera/gallery, chat, maps/travel, browser
            add("camera", "gallery", "photos")
            add("whatsapp", "messaging")
            add("maps", "gmaps", "geo")
            add("chrome", "browser")
        }
        in 15..18 -> {
            // Afternoon: music/video break, social, camera
            add("spotify", "music", "youtube")
            add("instagram", "tiktok", "facebook")
            add("camera", "gallery")
            add("chrome", "browser")
        }
        else -> {
            // Evening/night: music, video, chat, clock/alarm for tomorrow
            add("spotify", "music", "youtube", "netflix")
            add("whatsapp", "telegram", "messaging")
            add("deskclock", "clock")
            add("gallery", "photos")
        }
    }

    // Fill remaining slots with the first apps not already picked.
    for (app in apps) {
        if (picked.size >= 4) break
        if (app.flat !in excluded) {
            picked.add(app)
            excluded.add(app.flat)
        }
    }
    return picked.take(4)
}
