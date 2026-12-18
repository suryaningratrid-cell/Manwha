package org.elnix.dragonlauncher.services.island

import android.animation.ValueAnimator
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator

/**
 * Port no-root dari fitur 熄屏挂机 (FKColorOS): layar menjadi hitam sementara
 * aplikasi di bawahnya tetap berjalan. Keluar: ketuk 3 kali, tekan lama,
 * atau tombol power (matikan lalu nyalakan layar).
 */
object ScreenOffController {
	private var overlayView: View? = null
	private var screenReceiver: BroadcastReceiver? = null

	fun isShowing(): Boolean = overlayView != null

	fun toggle(context: Context) {
		if (isShowing()) hide(context) else show(context)
	}

	fun show(context: Context) {
		if (isShowing()) return
		val app = context.applicationContext
		val wm = app.getSystemService(WindowManager::class.java) ?: return

		val view = ScreenOffView(app)
		val params =
			WindowManager.LayoutParams(
				WindowManager.LayoutParams.MATCH_PARENT,
				WindowManager.LayoutParams.MATCH_PARENT,
				WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
				WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
					WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
				PixelFormat.TRANSLUCENT,
			)
		params.gravity = Gravity.CENTER
		params.title = "ManwhaScreenOff"

		try {
			wm.addView(view, params)
		} catch (_: Exception) {
			return
		}
		overlayView = view

		val receiver =
			object : BroadcastReceiver() {
				override fun onReceive(ctx: Context, intent: Intent) {
					// tombol power ditekan (layar benar-benar mati) → keluar
					hide(app)
				}
			}
		try {
			app.registerReceiver(receiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
			screenReceiver = receiver
		} catch (_: Exception) {
		}
	}

	fun hide(context: Context) {
		val app = context.applicationContext
		val view = overlayView ?: return
		overlayView = null
		val wm = app.getSystemService(WindowManager::class.java)
		try {
			wm?.removeView(view)
		} catch (_: Exception) {
		}
		screenReceiver?.let {
			try {
				app.unregisterReceiver(it)
			} catch (_: Exception) {
			}
		}
		screenReceiver = null
	}

	private class ScreenOffView(context: Context) : View(context) {
		private val blackPaint =
			Paint().apply {
				color = Color.BLACK
			}
		private val hintPaint =
			Paint(Paint.ANTI_ALIAS_FLAG).apply {
				color = Color.argb(150, 255, 255, 255)
				textSize = context.dp(13).toFloat()
				textAlign = Paint.Align.CENTER
			}

		private var tapTimestamps = LongArray(3)
		private var tapIndex = 0
		private var hintAlpha = 1f
		private val handler = Handler(Looper.getMainLooper())

		init {
			val animator = ValueAnimator.ofFloat(1f, 0f).apply {
				duration = 2500L
				startDelay = 1200L
				interpolator = DecelerateInterpolator()
				addUpdateListener { anim ->
					hintAlpha = anim.animatedValue as Float
					invalidate()
				}
			}
			animator.start()
		}

		override fun onDraw(canvas: Canvas) {
			canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), blackPaint)
			if (hintAlpha > 0.01f) {
				hintPaint.alpha = (150 * hintAlpha).toInt()
				canvas.drawText(
					context.getString(R.string.island_screenoff_hint),
					width / 2f,
					height / 2f,
					hintPaint,
				)
			}
		}

		override fun onTouchEvent(event: MotionEvent): Boolean {
			if (event.actionMasked == MotionEvent.ACTION_DOWN) {
				val now = System.currentTimeMillis()
				tapTimestamps[tapIndex % 3] = now
				tapIndex++
				val first = tapTimestamps.sorted().firstOrNull() ?: now
				if (tapIndex >= 3 && now - first < 700L) {
					handler.post { ScreenOffController.hide(context) }
					return true
				}
				// tekan lama (600ms) juga keluar
				handler.postDelayed({ ScreenOffController.hide(context) }, 600L)
				return true
			}
			if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
				handler.removeCallbacksAndMessages(null)
				return true
			}
			return true
		}
	}
}
