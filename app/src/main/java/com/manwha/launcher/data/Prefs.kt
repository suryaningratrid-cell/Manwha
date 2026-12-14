package com.manwha.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences

/** Home-screen visual style. COLOROS17 = \"Living Flow\" concept implemented originally (see AUDIT.md). */
enum class LauncherStyle { IOS27, COLOROS17 }

enum class IslandMode { POPUP, ALWAYS, OFF }

/** IOS_BLACK = iPhone-style black pill. FLUID_GLOW = ColorOS Fluid Cloud luminous capsule. */
enum class IslandStyle { IOS_BLACK, FLUID_GLOW }

class Prefs(context: Context) {
    private val sp: SharedPreferences = context.applicationContext.getSharedPreferences("manwha_prefs", Context.MODE_PRIVATE)

    fun style(): LauncherStyle =
        runCatching { LauncherStyle.valueOf(sp.getString(KEY_STYLE, LauncherStyle.IOS27.name)!!) }
            .getOrDefault(LauncherStyle.IOS27)

    fun setStyle(style: LauncherStyle) = sp.edit().putString(KEY_STYLE, style.name).apply()

    fun islandMode(): IslandMode =
        runCatching { IslandMode.valueOf(sp.getString(KEY_ISLAND_MODE, IslandMode.POPUP.name)!!) }
            .getOrDefault(IslandMode.POPUP)

    fun setIslandMode(mode: IslandMode) = sp.edit().putString(KEY_ISLAND_MODE, mode.name).apply()

    fun islandStyle(): IslandStyle =
        runCatching { IslandStyle.valueOf(sp.getString(KEY_ISLAND_STYLE, IslandStyle.IOS_BLACK.name)!!) }
            .getOrDefault(IslandStyle.IOS_BLACK)

    fun setIslandStyle(style: IslandStyle) = sp.edit().putString(KEY_ISLAND_STYLE, style.name).apply()

    fun circleEnabled(): Boolean = sp.getBoolean(KEY_CIRCLE, false)
    fun setCircleEnabled(enabled: Boolean) = sp.edit().putBoolean(KEY_CIRCLE, enabled).apply()

    fun starsEnabled(): Boolean = sp.getBoolean(KEY_STARS, true)
    fun setStarsEnabled(enabled: Boolean) = sp.edit().putBoolean(KEY_STARS, enabled).apply()

    /** Favourite apps shown on the circular launcher, stored as flattened component names. */
    fun circleFavorites(): List<String> =
        sp.getString(KEY_CIRCLE_FAVS, "")?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    fun setCircleFavorites(flatNames: List<String>) =
        sp.edit().putString(KEY_CIRCLE_FAVS, flatNames.distinct().take(24).joinToString(",")).apply()

    fun addCircleFavorite(flatName: String) {
        val current = circleFavorites().toMutableList()
        if (flatName !in current) {
            current.add(flatName)
            setCircleFavorites(current)
        }
    }

    companion object {
        private const val KEY_STYLE = "style"
        private const val KEY_ISLAND_MODE = "island_mode"
        private const val KEY_ISLAND_STYLE = "island_style"
        private const val KEY_CIRCLE = "circle_enabled"
        private const val KEY_STARS = "stars_enabled"
        private const val KEY_CIRCLE_FAVS = "circle_favorites"

        fun componentFromFlat(flat: String): ComponentName? = ComponentName.unflattenFromString(flat)
    }
}
