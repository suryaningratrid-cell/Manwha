package org.elnix.dragonlauncher.services.island

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.TextPaint
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import kotlin.math.sin

/**
 * Pil compact ala Dynamic Island: pill hitam dengan titik warna, teks singkat,
 * dan waveform animasi saat musik diputar. Tanpa root — digambar sebagai overlay.
 */
class PillView(context: Context) : View(context) {
	var onTap: (() -> Unit)? = null
	var onLongPress: (() -> Unit)? = null

	private var card: IslandCard? = null

	private val bgPaint =
		Paint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.argb(236, 10, 10, 12)
		}
	private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
	private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG)
	private val textPaint =
		TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.WHITE
			textSize = context.dp(12).toFloat()
		}

	private val handler = Handler(Looper.getMainLooper())
	private val longPressRunnable = Runnable { onLongPress?.invoke() }
	private val invalidateRunnable =
		object : Runnable {
			override fun run() {
				invalidate()
				postInvalidateOnAnimation()
				handler.postDelayed(this, 33L)
			}
		}

	fun bind(card: IslandCard?) {
		this.card = card
		val playing = isMediaPlaying()
		if (playing) {
			handler.removeCallbacks(invalidateRunnable)
			handler.post(invalidateRunnable)
		} else {
			handler.removeCallbacks(invalidateRunnable)
		}
		requestLayout()
		invalidate()
	}

	private fun isMediaPlaying(): Boolean =
		card?.kind == IslandCardKind.MEDIA && card?.sticky == true

	override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
		val width = context.dp(if (card == null) 64 else 240)
		val height = context.dp(IslandOverlayManager.PILL_HEIGHT_DP)
		setMeasuredDimension(width, height)
	}

	override fun onDraw(canvas: Canvas) {
		val w = width.toFloat()
		val h = height.toFloat()
		val radius = h / 2f
		canvas.drawRoundRect(RectF(0f, 0f, w, h), radius, radius, bgPaint)

		val c = card
		if (c == null) {
			// idle: titik kecil redup
			dotPaint.color = Color.argb(120, 255, 255, 255)
			canvas.drawCircle(w / 2f, h / 2f, context.dp(2).toFloat(), dotPaint)
			return
		}

		// titik warna jenis kartu
		dotPaint.color = colorFor(c.kind)
		val dotR = context.dp(3).toFloat()
		canvas.drawCircle(context.dp(12).toFloat(), h / 2f, dotR, dotPaint)

		val textLeft = context.dp(21).toFloat()
		if (isMediaPlaying()) {
			// waveform 5 titik di sisi kanan
			val waveRight = w - context.dp(10).toFloat()
			val phase = SystemClock.elapsedRealtime() / 120.0
			wavePaint.color = colorFor(IslandCardKind.MEDIA)
			for (i in 0 until 5) {
				val x = waveRight - context.dp(4 * (4 - i)).toFloat()
				val amp = (1.0 + 0.9 * sin(phase + i * 1.1)).toFloat()
				val r = (context.dp(2).toFloat() * amp).coerceAtLeast(1f)
				canvas.drawCircle(x, h / 2f, r, wavePaint)
			}
		}

		val maxTextW = w - textLeft - context.dp(14).toFloat()
		val text = if (c.kind == IslandCardKind.MEDIA) "♪ ${c.title}" else c.title
		val ellipsized = TextUtils.ellipsize(text, textPaint, maxTextW, TextUtils.TruncateAt.END)
		canvas.drawText(ellipsized, 0, ellipsized.length, textLeft, h / 2f + textPaint.textSize / 2.6f, textPaint)
	}

	private fun colorFor(kind: IslandCardKind): Int =
		when (kind) {
			IslandCardKind.NOTIFICATION -> Color.rgb(125, 211, 252)
			IslandCardKind.MEDIA -> Color.rgb(244, 114, 182)
			IslandCardKind.CHARGING -> Color.rgb(74, 222, 128)
			IslandCardKind.TEST -> Color.rgb(167, 139, 250)
		}

	override fun onTouchEvent(event: MotionEvent): Boolean {
		when (event.actionMasked) {
			MotionEvent.ACTION_DOWN -> {
				handler.removeCallbacks(longPressRunnable)
				handler.postDelayed(longPressRunnable, 550L)
				return true
			}
			MotionEvent.ACTION_UP -> {
				handler.removeCallbacks(longPressRunnable)
				onTap?.invoke()
				return true
			}
			MotionEvent.ACTION_CANCEL -> {
				handler.removeCallbacks(longPressRunnable)
				return true
			}
		}
		return super.onTouchEvent(event)
	}

	override fun onDetachedFromWindow() {
		super.onDetachedFromWindow()
		handler.removeCallbacks(invalidateRunnable)
		handler.removeCallbacks(longPressRunnable)
	}
}
