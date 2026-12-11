package org.koitharu.kotatsu.reader.ui.scan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.ColorUtils
import kotlin.math.ceil
import kotlin.math.roundToInt

internal class ScanPageView @JvmOverloads constructor(
	context: Context,
	attrs: AttributeSet? = null,
) : View(context, attrs) {
	var page: ScanPageImage? = null
		set(value) {
			field = value
			requestLayout()
			invalidate()
		}
	var showTranslation = true
		set(value) { field = value; invalidate() }
	var cleanupPatches: List<CleanedTextPatch> = emptyList()
		set(value) { field = value; invalidate() }
	var cropMode = false
		set(value) {
			field = value
			if (!value) updateSelection(null)
			invalidate()
		}
	var onSelectionChanged: (Rect?) -> Unit = {}
	var selection: Rect? = null
		private set
	private var overlays = emptyList<Overlay>()
	private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
	private var scale = 1f
	private var startX = 0
	private var startY = 0
	private var selecting = false

	fun showBlocks(blocks: List<ScanTranslation>) {
		overlays = blocks.map { item ->
			val box = RectF(item.box)
			val padding = (box.height() / 12).coerceIn(1f, 6f)
			val w = (box.width() - padding * 2).roundToInt().coerceAtLeast(1)
			val h = (box.height() - padding * 2).coerceAtLeast(1f)
			val foreground = if (ColorUtils.calculateLuminance(item.background) >= 0.18) Color.BLACK else Color.WHITE
			// Binary-search text fitting adapted from Tachiyomi AT's SmartTranslationBlock.
			fun layoutAt(size: Float): StaticLayout {
				val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = foreground; textSize = size }
				return StaticLayout.Builder.obtain(item.translated, 0, item.translated.length, text, w)
					.setAlignment(Layout.Alignment.ALIGN_CENTER)
					.setIncludePad(false)
					.setMaxLines((h / (text.fontMetrics.descent - text.fontMetrics.ascent)).toInt().coerceAtLeast(1))
					.setEllipsize(TextUtils.TruncateAt.END)
					.build()
			}
			var low = 5
			var high = (h / 1.2f).toInt().coerceIn(low, 44)
			var layout = layoutAt(low.toFloat())
			while (low <= high) {
				val mid = (low + high) / 2
				val candidate = layoutAt(mid.toFloat())
				if (candidate.lineCount > 0 && candidate.getEllipsisCount(candidate.lineCount - 1) == 0 && candidate.height <= h) {
					layout = candidate
					low = mid + 1
				} else high = mid - 1
			}
			Overlay(box, layout, padding, item.background)
		}
		invalidate()
	}

	override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
		val width = MeasureSpec.getSize(widthMeasureSpec)
		val image = page
		scale = if (image == null || width == 0) 1f else width.toFloat() / image.width
		setMeasuredDimension(width, image?.let { ceil(it.height * scale).toInt() } ?: 0)
	}

	override fun onDraw(canvas: Canvas) {
		val image = page ?: return
		canvas.save()
		canvas.scale(scale, scale)
		image.draw(canvas, Rect(0, 0, image.width, image.height))
		if (cleanupPatches.isNotEmpty() && !cropMode) {
			val clip = canvas.clipBounds
			for ((box, bitmap) in cleanupPatches) {
				if (Rect.intersects(clip, box)) canvas.drawBitmap(bitmap, null, box, null)
			}
		} else if (showTranslation && !cropMode) {
			val clip = RectF(canvas.clipBounds)
			for ((box, layout, padding, background) in overlays) {
				if (!RectF.intersects(clip, box)) continue
				paint.color = background
				paint.style = Paint.Style.FILL
				canvas.drawRect(box, paint)
				canvas.save()
				canvas.clipRect(box)
				canvas.translate(box.left + padding, box.top + ((box.height() - layout.height) / 2).coerceAtLeast(0f))
				layout.draw(canvas)
				canvas.restore()
			}
		}
		selection?.let { box ->
			paint.color = 0x3349dce8
			paint.style = Paint.Style.FILL
			canvas.drawRect(box, paint)
			paint.color = Color.CYAN
			paint.style = Paint.Style.STROKE
			paint.strokeWidth = 2f / scale
			canvas.drawRect(box, paint)
		}
		canvas.restore()
	}

	override fun onTouchEvent(event: MotionEvent): Boolean {
		val image = page ?: return false
		if (!cropMode) return false
		val x = (event.x / scale).roundToInt().coerceIn(0, image.width)
		val y = (event.y / scale).roundToInt().coerceIn(0, image.height)
		when (event.actionMasked) {
			MotionEvent.ACTION_DOWN -> {
				parent.requestDisallowInterceptTouchEvent(true)
				startX = x
				startY = y
				selecting = true
				updateSelection(null)
			}
			MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> if (selecting) {
				val rect = Rect(minOf(startX, x), minOf(startY, y), maxOf(startX, x), maxOf(startY, y))
				updateSelection(rect.takeIf { it.width() >= 8 && it.height() >= 8 })
				if (event.actionMasked == MotionEvent.ACTION_UP) {
					selecting = false
					parent.requestDisallowInterceptTouchEvent(false)
					performClick()
				}
			}
			MotionEvent.ACTION_CANCEL -> {
				selecting = false
				updateSelection(null)
				parent.requestDisallowInterceptTouchEvent(false)
			}
		}
		return true
	}

	override fun performClick(): Boolean = super.performClick()

	private fun updateSelection(value: Rect?) {
		selection = value
		onSelectionChanged(value)
		invalidate()
	}

	private data class Overlay(val bounds: RectF, val layout: StaticLayout, val padding: Float, val background: Int)
}
