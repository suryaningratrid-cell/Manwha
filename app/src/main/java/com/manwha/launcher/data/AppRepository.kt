package com.manwha.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.provider.Settings
import java.util.Locale

data class LauncherApp(
    val label: String,
    val packageName: String,
    val className: String,
    val icon: Bitmap?
) {
    val component: ComponentName get() = ComponentName(packageName, className)
    val flat: String get() = component.flattenToString()
}

/** Converts any app drawable (including adaptive icons) into a bitmap for Compose. */
fun Drawable.toBitmapOrNull(sizePx: Int = 144): Bitmap? {
    return try {
        val w = if (intrinsicWidth > 0) intrinsicWidth else sizePx
        val h = if (intrinsicHeight > 0) intrinsicHeight else sizePx
        val bitmap = Bitmap.createBitmap(w.coerceAtLeast(1), h.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bitmap
    } catch (_: Exception) {
        null
    }
}

/** Grayscale copy used by the monochrome icon mode (CALMA-style trait, AUDIT.md v0.3). */
private fun Bitmap.toMonochrome(): Bitmap {
    val out = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint().apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
    }
    canvas.drawBitmap(this, 0f, 0f, paint)
    return out
}

/** Loads every app that can be launched from a home screen (uses <queries>, no QUERY_ALL_PACKAGES). */
fun loadLauncherApps(context: Context, monochrome: Boolean = false): List<LauncherApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolved = try {
        pm.queryIntentActivities(intent, 0)
    } catch (_: Exception) {
        emptyList()
    }
    val seen = HashSet<String>()
    val apps = ArrayList<LauncherApp>()
    for (info in resolved) {
        val activity = info.activityInfo ?: continue
        val component = ComponentName(activity.packageName, activity.name)
        val flat = component.flattenToString()
        if (!seen.add(flat)) continue
        val label = info.loadLabel(pm)?.toString()?.ifBlank { activity.packageName } ?: activity.packageName
        val baseIcon = info.loadIcon(pm)?.toBitmapOrNull()
        val icon = if (monochrome && baseIcon != null) baseIcon.toMonochrome() else baseIcon
        apps.add(
            LauncherApp(
                label = label,
                packageName = activity.packageName,
                className = activity.name,
                icon = icon
            )
        )
    }
    return apps.sortedBy { it.label.lowercase(Locale.getDefault()) }
}

fun launchApp(context: Context, app: LauncherApp) {
    try {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = app.component
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        // Fall back to the package launch intent if the component moved.
        try {
            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(it)
            }
        } catch (_: Exception) {
            // Nothing sensible left to do; the launcher stays in front.
        }
    }
}

fun openAppInfo(context: Context, packageName: String) {
    try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

fun uninstallApp(context: Context, packageName: String) {
    try {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (_: Exception) {
    }
}

/** Real battery percentage from the sticky battery broadcast (-1 when unavailable). */
fun batteryPercent(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return -1
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    return if (level >= 0 && scale > 0) (level * 100 / scale) else -1
}

/**
 * Picks up to [max] well-known system apps for the dock
 * (phone / messages / browser / camera), filling the rest with the first
 * apps alphabetically that are not already in the dock.
 */
fun resolveDockApps(context: Context, apps: List<LauncherApp>, max: Int = 4): List<LauncherApp> {
    val byPackage = apps.associateBy { it.packageName }
    val candidates = listOf(
        listOf("com.google.android.dialer", "com.samsung.android.dialer", "com.miui.securitycenter", "com.oplus.phone"),
        listOf("com.google.android.apps.messaging", "com.samsung.android.messaging", "com.google.android.gm"),
        listOf("com.android.chrome", "org.mozilla.firefox", "com.samsung.android.app.sbrowser"),
        listOf("com.google.android.GoogleCamera", "com.samsung.android.camera", "com.oplus.camera", "com.miui.gallery")
    )
    val result = ArrayList<LauncherApp>()
    for (group in candidates) {
        if (result.size >= max) break
        val found = group.firstNotNullOfOrNull { byPackage[it] }
        if (found != null && found !in result) result.add(found)
    }
    for (app in apps) {
        if (result.size >= max) break
        if (app !in result) result.add(app)
    }
    return result.take(max)
}
