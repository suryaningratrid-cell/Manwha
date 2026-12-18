package org.elnix.dragonlauncher.services.island

import android.content.Context
import android.content.SharedPreferences

/** SharedPreferences untuk Manwha Island. Semua akses lewat object ini. */
object IslandPrefs {
	private const val FILE = "manwha_island"

	private const val KEY_ENABLED = "enabled"
	private const val KEY_IDLE_PILL = "idle_pill"
	private const val KEY_Y_OFFSET = "y_offset_dp"
	private const val KEY_SCALE = "scale_pct"
	private const val KEY_ONGOING_ONLY = "ongoing_only"
	private const val KEY_BLOCKED = "blocked_packages"
	private const val KEY_AUTO_COLLAPSE_SEC = "auto_collapse_sec"

	fun prefs(context: Context): SharedPreferences =
		context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

	fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, true)

	fun setEnabled(context: Context, value: Boolean) {
		prefs(context).edit().putBoolean(KEY_ENABLED, value).apply()
	}

	fun showIdlePill(context: Context): Boolean = prefs(context).getBoolean(KEY_IDLE_PILL, true)

	fun setShowIdlePill(context: Context, value: Boolean) {
		prefs(context).edit().putBoolean(KEY_IDLE_PILL, value).apply()
	}

	/** Offset vertikal pil dari atas layar, dalam dp. */
	fun yOffsetDp(context: Context): Int = prefs(context).getInt(KEY_Y_OFFSET, 8)

	fun setYOffsetDp(context: Context, value: Int) {
		prefs(context).edit().putInt(KEY_Y_OFFSET, value).apply()
	}

	/** Skala kartu dalam persen (80..140). */
	fun scalePercent(context: Context): Int = prefs(context).getInt(KEY_SCALE, 100)

	fun setScalePercent(context: Context, value: Int) {
		prefs(context).edit().putInt(KEY_SCALE, value).apply()
	}

	fun ongoingOnly(context: Context): Boolean = prefs(context).getBoolean(KEY_ONGOING_ONLY, false)

	fun setOngoingOnly(context: Context, value: Boolean) {
		prefs(context).edit().putBoolean(KEY_ONGOING_ONLY, value).apply()
	}

	fun blockedPackages(context: Context): Set<String> =
		prefs(context).getStringSet(KEY_BLOCKED, emptySet()) ?: emptySet()

	fun autoCollapseSec(context: Context): Int = prefs(context).getInt(KEY_AUTO_COLLAPSE_SEC, 4)

	fun setAutoCollapseSec(context: Context, value: Int) {
		prefs(context).edit().putInt(KEY_AUTO_COLLAPSE_SEC, value).apply()
	}
}
