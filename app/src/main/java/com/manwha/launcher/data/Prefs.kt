package com.manwha.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Home-screen visual style.
 * COLOROS17 = Living Flow concept implemented originally (see AUDIT.md).
 * CIRCLE   = group-circles home screen (CircleLauncher concept, AUDIT.md addendum).
 * ONEUI    = Samsung One UI-inspired style from official Samsung descriptions
 *            (curves/circles, blur, standard grid, widget cards — AUDIT.md v0.3).
 * COLOROS16 = second ColorOS theme: generic traits audited from a ColorOS 16
 *            inspired GitHub launcher (accent palettes, icon shapes, label
 *            toggle) reimplemented originally — no code copied (no licence).
 */
enum class LauncherStyle { IOS27, COLOROS17, CIRCLE, ONEUI, COLOROS16 }

enum class IslandMode { POPUP, ALWAYS, OFF }

/** IOS_BLACK = iPhone-style black pill. FLUID_GLOW = ColorOS Fluid Cloud luminous capsule. */
enum class IslandStyle { IOS_BLACK, FLUID_GLOW }

/** Icon corner shapes (ColorOS 16 launcher trait audited in AUDIT.md: squircle / rounded / circular). */
enum class IconShape { SQUIRCLE, ROUNDED, CIRCLE }

/**
 * A circle-launcher group: a coloured circle holding up to 8 apps,
 * shown as a ring when tapped. Model concept audited from
 * Marco-Hazan/CircleLauncher (no licence there, so this is original code).
 */
data class CircleGroup(
    val name: String,
    val color: Int,
    val apps: MutableList<String> = mutableListOf()
)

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

    fun lockClockStyle(): Int = sp.getInt(KEY_LOCK_CLOCK, 0)
    fun setLockClockStyle(index: Int) = sp.edit().putInt(KEY_LOCK_CLOCK, index).apply()

    /**
     * Accent colour (ARGB). 0 = follow the system Material You palette
     * (API 31+, the ColorOS wallpaper-colour behaviour audited from
     * creolben/Oppo_N6_Louncher); resolve via resolveAccentColor().
     */
    fun accentColor(): Int = sp.getInt(KEY_ACCENT, 0)
    fun setAccentColor(colorArgb: Int) = sp.edit().putInt(KEY_ACCENT, colorArgb).apply()

    fun iconShape(): IconShape =
        runCatching { IconShape.valueOf(sp.getString(KEY_ICON_SHAPE, IconShape.SQUIRCLE.name)!!) }
            .getOrDefault(IconShape.SQUIRCLE)

    fun setIconShape(shape: IconShape) = sp.edit().putString(KEY_ICON_SHAPE, shape.name).apply()

    /** Show app labels under home-screen icons (One UI 7 / ColorOS 16 trait). */
    fun showLabels(): Boolean = sp.getBoolean(KEY_SHOW_LABELS, true)
    fun setShowLabels(show: Boolean) = sp.edit().putBoolean(KEY_SHOW_LABELS, show).apply()

    /** Grayscale/monochrome icons (CALMA icon-pack trait for ColorOS 16). */
    fun monoIcons(): Boolean = sp.getBoolean(KEY_MONO_ICONS, false)
    fun setMonoIcons(enabled: Boolean) = sp.edit().putBoolean(KEY_MONO_ICONS, enabled).apply()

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

    /** Circle-launcher groups as JSON. Returns null when nothing was ever saved. */
    fun loadCircleGroups(): MutableList<CircleGroup>? {
        val raw = sp.getString(KEY_CIRCLE_GROUPS, null) ?: return null
        return try {
            val array = JSONArray(raw)
            val result = mutableListOf<CircleGroup>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val appsArray = obj.optJSONArray("apps") ?: JSONArray()
                val apps = mutableListOf<String>()
                for (j in 0 until appsArray.length()) {
                    apps.add(appsArray.optString(j))
                }
                result.add(
                    CircleGroup(
                        name = obj.optString("name", "Grup"),
                        color = obj.optInt("color", DEFAULT_GROUP_COLOR),
                        apps = apps.filter { it.isNotBlank() }.toMutableList()
                    )
                )
            }
            result
        } catch (_: Exception) {
            null
        }
    }

    fun saveCircleGroups(groups: List<CircleGroup>) {
        val array = JSONArray()
        for (group in groups) {
            val obj = JSONObject()
            obj.put("name", group.name)
            obj.put("color", group.color)
            val appsArray = JSONArray()
            for (flat in group.apps) appsArray.put(flat)
            obj.put("apps", appsArray)
            array.put(obj)
        }
        sp.edit().putString(KEY_CIRCLE_GROUPS, array.toString()).apply()
    }

    companion object {
        private const val KEY_STYLE = "style"
        private const val KEY_ISLAND_MODE = "island_mode"
        private const val KEY_ISLAND_STYLE = "island_style"
        private const val KEY_CIRCLE = "circle_enabled"
        private const val KEY_STARS = "stars_enabled"
        private const val KEY_CIRCLE_FAVS = "circle_favorites"
        private const val KEY_CIRCLE_GROUPS = "circle_groups"
        private const val KEY_LOCK_CLOCK = "lock_clock_style"
        private const val KEY_ACCENT = "accent_color"
        private const val KEY_ICON_SHAPE = "icon_shape"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_MONO_ICONS = "mono_icons"

        const val DEFAULT_GROUP_COLOR: Int = 0xFF2563EB.toInt()
        const val DEFAULT_ACCENT: Int = 0xFF38BDF8.toInt()

        fun componentFromFlat(flat: String): ComponentName? = ComponentName.unflattenFromString(flat)
    }
}

/**
 * Sensible default circle groups guessed from package names
 * (social / media / system). Groups that end up empty are dropped.
 */
fun defaultCircleGroups(apps: List<LauncherApp>): MutableList<CircleGroup> {
    fun pick(vararg keywords: String): MutableList<String> =
        apps.filter { app ->
            keywords.any { keyword -> app.packageName.contains(keyword, ignoreCase = true) }
        }.map { it.flat }.take(8).toMutableList()

    val groups = mutableListOf<CircleGroup>()
    val social = pick("whatsapp", "telegram", "instagram", "facebook", "messenger", "tiktok", "twitter", "discord")
    if (social.isNotEmpty()) groups.add(CircleGroup("Sosial", 0xFF7C3AED.toInt(), social))
    val media = pick("youtube", "spotify", "netflix", "gallery", "video", "music", "photos")
    if (media.isNotEmpty()) groups.add(CircleGroup("Media", 0xFF059669.toInt(), media))
    val system = pick("dialer", "phone", "settings", "clock", "calendar", "messages", "camera", "browser", "chrome")
    if (system.isNotEmpty()) groups.add(CircleGroup("Sistem", 0xFF2563EB.toInt(), system))
    return groups
}
