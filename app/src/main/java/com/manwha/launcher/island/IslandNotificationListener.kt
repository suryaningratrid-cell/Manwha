package com.manwha.launcher.island

import android.app.Notification
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import com.manwha.launcher.data.IslandMode
import com.manwha.launcher.data.IslandStyle
import com.manwha.launcher.data.Prefs
import com.manwha.launcher.util.canDrawOverlays
import com.manwha.launcher.util.resolveAccentColor

/**
 * Dynamic Island engine — original implementation following the standard
 * pattern audited in AUDIT.md (NotificationListenerService + a WindowManager
 * overlay pill floating below the status bar). No root, no Shizuku.
 *
 * The pill floats below the status bar on purpose so a centred punch-hole
 * camera is never covered.
 */
class IslandNotificationListener : NotificationListenerService() {

    private var windowManager: WindowManager? = null
    private var islandView: TextView? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var hideRunnable: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refresh()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refresh()
    }

    override fun onListenerConnected() {
        refresh()
    }

    override fun onDestroy() {
        removeIslandView()
        super.onDestroy()
    }

    private fun refresh() {
        val items = readActiveNotifications()
        IslandStore.update(items)
        handleIsland(items)
    }

    private fun readActiveNotifications(): List<IslandNotification> {
        val active = try {
            activeNotifications
        } catch (_: Exception) {
            null
        } ?: return emptyList()

        return active
            .filter { it.packageName != packageName }
            .map { sbn ->
                val notification: Notification = sbn.notification
                val extras = notification.extras
                val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                IslandNotification(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title,
                    text = text,
                    postTime = sbn.postTime
                )
            }
            .sortedByDescending { it.postTime }
    }

    private fun handleIsland(items: List<IslandNotification>) {
        val prefs = Prefs(this)
        val mode = prefs.islandMode()
        if (mode == IslandMode.OFF) {
            removeIslandView()
            return
        }
        if (!canDrawOverlays(this)) return // in-launcher pill still works without this
        if (items.isEmpty()) {
            removeIslandView()
            return
        }

        val latest = items.first()
        val label = if (mode == IslandMode.ALWAYS) {
            if (items.size > 1) "${items.size} notifikasi" else
                listOf(latest.title, latest.text).filter { it.isNotBlank() }.joinToString(": ")
                    .ifBlank { "Notifikasi" }.take(48)
        } else {
            listOf(latest.title, latest.text).filter { it.isNotBlank() }.joinToString(": ")
                .ifBlank { "Notifikasi baru" }.take(48)
        }
        val accent = resolveAccentColor(this, prefs.accentColor())
        showIslandView(label, prefs.islandStyle(), accent)

        if (mode == IslandMode.POPUP) {
            hideRunnable?.let { mainHandler.removeCallbacks(it) }
            val runnable = Runnable { removeIslandView() }
            hideRunnable = runnable
            mainHandler.postDelayed(runnable, POPUP_DURATION_MS)
        }
    }

    private fun showIslandView(label: String, style: IslandStyle, accent: Int) {
        val wm = windowManager ?: return
        val view = islandView ?: createIslandView(style, accent).also { created ->
            islandView = created
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = statusBarHeightPx() + dpToPx(10)
            }
            try {
                wm.addView(created, params)
            } catch (_: Exception) {
                islandView = null
                return
            }
        }
        view.background = pillBackground(style, accent)
        view.text = label
    }

    private fun createIslandView(style: IslandStyle, accent: Int): TextView {
        return TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            maxLines = 1
            setPadding(dpToPx(18), dpToPx(9), dpToPx(18), dpToPx(9))
            background = pillBackground(style, accent)
        }
    }

    private fun pillBackground(style: IslandStyle, accent: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(999).toFloat()
            if (style == IslandStyle.FLUID_GLOW) {
                // ColorOS Fluid Cloud inspired: translucent luminous capsule.
                setColor(Color.argb(225, 16, 24, 48))
                setStroke(dpToPx(1), accent)
            } else {
                setColor(Color.BLACK)
            }
        }
    }

    private fun removeIslandView() {
        hideRunnable?.let { mainHandler.removeCallbacks(it) }
        hideRunnable = null
        val view = islandView ?: return
        try {
            windowManager?.removeView(view)
        } catch (_: Exception) {
        }
        islandView = null
    }

    private fun statusBarHeightPx(): Int {
        val resId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resId > 0) resources.getDimensionPixelSize(resId) else dpToPx(24)
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density + 0.5f).toInt()

    companion object {
        private const val POPUP_DURATION_MS = 4000L
    }
}
