package org.elnix.dragonlauncher.services.island

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import android.view.animation.OvershootInterpolator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Kartu expanded ala Dynamic Island: header, judul, deskripsi, progress,
 * dan tombol aksi (Buka/Tutup atau kontrol musik). Digambar penuh di Canvas.
 */
class CardView(context: Context) : View(context) {
	var onCollapse: (() -> Unit)? = null

	private var card: IslandCard? = null
	private var titleLayout: StaticLayout? = null
	private var subtitleLayout: StaticLayout? = null
	private val buttonHitRects = ArrayList<Pair<RectF, IslandButton>>()

	private val bgPaint =
		Paint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.argb(243, 22, 22, 26)
		}
	private val headerPaint =
		TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.argb(160, 255, 255, 255)
			textSize = context.dp(10).toFloat()
		}
	private val titlePaint =
		TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.WHITE
			textSize = context.dp(15).toFloat()
			isFakeBoldText = true
		}
	private val subtitlePaint =
		TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.argb(200, 255, 255, 255)
			textSize = context.dp(12.5).toFloat()
		}
	private val buttonPaint =
		Paint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.argb(38, 255, 255, 255)
		}
	private val buttonTextPaint =
		TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.WHITE
			textSize = context.dp(12).toFloat()
			isFakeBoldText = true
		}
	private val progressBgPaint =
		Paint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.argb(50, 255, 255, 255)
		}
	private val progressFgPaint =
		Paint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.WHITE
		}

	private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

	fun bind(card: IslandCard) {
		this.card = card
		buildLayouts()
		requestLayout()
		invalidate()
	}

	fun animateIn() {
		alpha = 0f
		scaleX = 0.6f
		scaleY = 0.6f
		animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(220L).setInterpolator(OvershootInterpolator(1.25f)).start()
	}

	fun animateOut(onEnd: () -> Unit) {
		animate()
			.alpha(0f)
			.scaleX(0.6f)
			.scaleY(0.6f)
			.setDuration(160L)
			.setListener(
				object : AnimatorListenerAdapter() {
					override fun onAnimationEnd(animation: Animator) {
						animate().setListener(null)
						onEnd()
					}
				},
			)
			.start()
	}

	private fun buildLayouts() {
		val c = card ?: return
		val scale = IslandPrefs.scalePercent(context) / 100f
		val textWidth = (context.dp(280) * scale).toInt() - context.dp(28)
		titleLayout =
			StaticLayout.Builder
				.obtain(c.title, 0, c.title.length, titlePaint, textWidth)
				.setMaxLines(2)
				.setAlignment(Layout.Alignment.ALIGN_NORMAL)
				.setEllipsize(TextUtils.TruncateAt.END)
				.build()
		val subtitle = c.subtitle
		subtitleLayout =
			if (subtitle.isEmpty()) {
				null
			} else {
				StaticLayout.Builder
					.obtain(subtitle, 0, subtitle.length, subtitlePaint, textWidth)
					.setMaxLines(3)
					.setAlignment(Layout.Alignment.ALIGN_NORMAL)
					.setEllipsize(TextUtils.TruncateAt.END)
					.build()
			}
	}

	override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
		val scale = IslandPrefs.scalePercent(context) / 100f
		val width = (context.dp(300) * scale).toInt()
		val pad = context.dp(14)
		var height = pad + context.dp(12) // header
		titleLayout?.let { height += it.height + context.dp(2) }
		subtitleLayout?.let { height += it.height + context.dp(2) }
		val c = card
		if (c != null && c.progress in 0..100) {
			height += context.dp(10) + context.dp(2)
		}
		if (c != null && c.buttons.isNotEmpty()) {
			height += context.dp(8) + context.dp(32)
		}
		height += pad
		setMeasuredDimension(width, height)
	}

	override fun onDraw(canvas: Canvas) {
		val c = card ?: return
		val w = width.toFloat()
		val h = height.toFloat()
		val pad = context.dp(14).toFloat()
		val radius = context.dp(20).toFloat()
		canvas.drawRoundRect(RectF(0f, 0f, w, h), radius, radius, bgPaint)

		var y = pad

		// header: nama app · jam
		val headerText = "${c.appName} · ${timeFormat.format(Date())}"
		canvas.drawText(headerText, pad, y + context.dp(8), headerPaint)
		y += context.dp(12)

		titleLayout?.let {
			canvas.save()
			canvas.translate(pad, y)
			it.draw(canvas)
			canvas.restore()
			y += it.height + context.dp(2)
		}
		subtitleLayout?.let {
			canvas.save()
			canvas.translate(pad, y)
			it.draw(canvas)
			canvas.restore()
			y += it.height + context.dp(2)
		}

		if (c.progress in 0..100) {
			val barH = context.dp(4).toFloat()
			val barTop = y + context.dp(4)
			val barRect = RectF(pad, barTop, w - pad, barTop + barH)
			canvas.drawRoundRect(barRect, barH / 2f, barH / 2f, progressBgPaint)
			val frac = c.progress / 100f
			if (frac > 0f) {
				val fgRect = RectF(pad, barTop, pad + (w - 2 * pad) * frac, barTop + barH)
				canvas.drawRoundRect(fgRect, barH / 2f, barH / 2f, progressFgPaint)
			}
			y = barTop + barH + context.dp(2)
		}

		if (c.buttons.isNotEmpty()) {
			val n = c.buttons.size
			val gap = context.dp(6)
			val btnH = context.dp(32).toFloat()
			val btnTop = y + context.dp(8)
			val totalGap = gap * (n - 1)
			val btnW = (w - 2 * pad - totalGap) / n
			buttonHitRects.clear()
			for ((i, button) in c.buttons.withIndex()) {
				val left = pad + i * (btnW + gap)
				val rect = RectF(left, btnTop, left + btnW, btnTop + btnH)
				canvas.drawRoundRect(rect, context.dp(10).toFloat(), context.dp(10).toFloat(), buttonPaint)
				val label = button.label
				val tw = buttonTextPaint.measureText(label)
				canvas.drawText(
					label,
					rect.centerX() - tw / 2f,
					rect.centerY() + buttonTextPaint.textSize / 2.8f,
					buttonTextPaint,
				)
				buttonHitRects.add(rect to button)
			}
		}
	}

	override fun onTouchEvent(event: MotionEvent): Boolean {
		if (event.actionMasked == MotionEvent.ACTION_UP) {
			val x = event.x
			val y = event.y
			for ((rect, button) in buttonHitRects) {
				if (rect.contains(x, y)) {
					button.action.invoke()
					return true
				}
			}
			onCollapse?.invoke()
			return true
		}
		return super.onTouchEvent(event)
	}
}
