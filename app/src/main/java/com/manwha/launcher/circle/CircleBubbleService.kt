package com.manwha.launcher.circle

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Shader
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.manwha.launcher.util.canDrawOverlays
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draggable circular bubble (layar melayang). Drag to move it anywhere,
 * it snaps to the nearest screen edge on release; tap opens the circular
 * app menu. Implemented as a foreground service with a WindowManager
 * overlay view — the standard no-root pattern (see AUDIT.md).
 */
class CircleBubbleService : Service() {

    private var windowManager: WindowManager? = null
    private var bubbleView: BubbleView? = null
    private var layoutParams: WindowManager.LayoutParams? = null

    // Long-press on the bubble opens the Snap Key sheet in the launcher.
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var longPressRunnable: Runnable? = null
    private var longPressFired = false

    private inner class BubbleView(context: Context) : View(context) {
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
        }
        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val radius = minOf(width, height) / 2f - 2f

            val gradient = LinearGradient(
                cx - radius, cy - radius, cx + radius, cy + radius,
                Color.argb(235, 24, 28, 70), Color.argb(235, 56, 120, 190),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = gradient
            fillPaint.style = Paint.Style.FILL
            canvas.drawCircle(cx, cy, radius, fillPaint)

            ringPaint.color = Color.argb(220, 165, 220, 252)
            ringPaint.strokeWidth = radius * 0.07f
            canvas.drawCircle(cx, cy, radius * 0.78f, ringPaint)

            // eight orbit dots
            for (i in 0 until 8) {
                val angle = i * (Math.PI / 4.0)
                val dotRadius = radius * (if (i % 2 == 0) 0.09f else 0.06f)
                dotPaint.alpha = if (i % 2 == 0) 255 else 170
                canvas.drawCircle(
                    cx + (radius * 0.78f * cos(angle)).toFloat(),
                    cy + (radius * 0.78f * sin(angle)).toFloat(),
                    dotRadius, dotPaint
                )
            }
            // centre sparkle dot
            dotPaint.alpha = 255
            canvas.drawCircle(cx, cy, radius * 0.16f, dotPaint)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundCompat()
        if (bubbleView == null) showBubble()
        return START_STICKY
    }

    private fun showBubble() {
        val wm = windowManager ?: return
        val sizePx = (60 * resources.displayMetrics.density + 0.5f).toInt()
        val view = BubbleView(this)
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = resources.displayMetrics.widthPixels - sizePx - dpToPx(8)
            y = resources.displayMetrics.heightPixels / 2
        }
        layoutParams = params
        bubbleView = view
        attachDragListener(view, params, sizePx)
        try {
            wm.addView(view, params)
        } catch (_: Exception) {
            bubbleView = null
        }
    }

    private fun attachDragListener(view: View, params: WindowManager.LayoutParams, sizePx: Int) {
        var downRawX = 0f
        var downRawY = 0f
        var startX = 0
        var startY = 0
        var moved = false

        view.setOnTouchListener { _, event ->
            val wm = windowManager
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startX = params.x
                    startY = params.y
                    moved = false
                    longPressFired = false
                    longPressRunnable?.let { mainHandler.removeCallbacks(it) }
                    val runnable = Runnable {
                        if (!moved) {
                            longPressFired = true
                            openSnapKey()
                        }
                    }
                    longPressRunnable = runnable
                    mainHandler.postDelayed(runnable, 450L)
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (wm == null) return@setOnTouchListener false
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (abs(dx) > dpToPx(6) || abs(dy) > dpToPx(6)) moved = true
                    val maxX = (resources.displayMetrics.widthPixels - sizePx).coerceAtLeast(0)
                    val maxY = (resources.displayMetrics.heightPixels - sizePx).coerceAtLeast(0)
                    params.x = (startX + dx).coerceIn(0, maxX)
                    params.y = (startY + dy).coerceIn(0, maxY)
                    try {
                        wm.updateViewLayout(view, params)
                    } catch (_: Exception) {
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    longPressRunnable?.let { mainHandler.removeCallbacks(it) }
                    if (wm != null && !longPressFired) {
                        if (!moved) {
                            openCircleMenu()
                        } else {
                            // snap to nearest horizontal edge
                            val centre = params.x + sizePx / 2
                            params.x = if (centre < resources.displayMetrics.widthPixels / 2) 0
                            else (resources.displayMetrics.widthPixels - sizePx).coerceAtLeast(0)
                            try {
                                wm.updateViewLayout(view, params)
                            } catch (_: Exception) {
                            }
                        }
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun openSnapKey() {
        try {
            val intent = Intent(this, com.manwha.launcher.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_SNAP, true)
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun openCircleMenu() {
        try {
            val intent = Intent(this, CircleMenuActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun startForegroundCompat() {
        val channelId = "manwha_circle_bubble"
        val manager = getSystemService(NOTIFICATION_SERVICE) as? NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Lingkaran melayang",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Bubble lingkaran pembuka aplikasi" }
            manager?.createNotificationChannel(channel)
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Lingkaran Manwha aktif")
            .setContentText("Ketuk bola lingkaran untuk membuka aplikasi favorit")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
            try {
                startForeground(NOTIFICATION_ID, notification)
            } catch (_: Exception) {
            }
        }
    }

    override fun onDestroy() {
        bubbleView?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
            }
        }
        bubbleView = null
        super.onDestroy()
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density + 0.5f).toInt()

    companion object {
        const val EXTRA_OPEN_SNAP = "open_snap_key"
        private const val NOTIFICATION_ID = 4201

        fun start(context: Context) {
            try {
                val intent = Intent(context, CircleBubbleService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (_: Exception) {
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, CircleBubbleService::class.java))
            } catch (_: Exception) {
            }
        }
    }
}
