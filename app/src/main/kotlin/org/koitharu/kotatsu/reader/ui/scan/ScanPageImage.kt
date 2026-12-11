package org.koitharu.kotatsu.reader.ui.scan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import org.koitharu.kotatsu.core.image.BitmapDecoderCompat
import org.koitharu.kotatsu.core.util.ext.isZipUri
import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipFile

/** Shared coordinate space for preview, OCR, and PNG export. Decoding is bounded before allocation. */
internal class ScanPageImage private constructor(val width: Int, val height: Int, private val tiles: List<Tile>) {
	private data class Tile(val bitmap: Bitmap, val bounds: Rect)
	private val paint = Paint(Paint.FILTER_BITMAP_FLAG)

	fun draw(canvas: Canvas, bounds: Rect) {
		val clip = canvas.clipBounds
		for ((bitmap, tileBounds) in tiles) {
			if (Rect.intersects(bounds, tileBounds) && Rect.intersects(clip, tileBounds)) {
				canvas.drawBitmap(bitmap, null, tileBounds, paint)
			}
		}
	}

	fun crop(region: Rect): Bitmap {
		require(Rect(0, 0, width, height).contains(region) && !region.isEmpty)
		val bitmap = Bitmap.createBitmap(region.width(), region.height(), Bitmap.Config.ARGB_8888)
		val canvas = Canvas(bitmap)
		canvas.translate(-region.left.toFloat(), -region.top.toFloat())
		draw(canvas, region)
		return bitmap
	}

	fun maskColor(box: Rect): Int {
		val points = listOf(box.left - 2 to box.top - 2, box.right + 2 to box.top - 2,
			box.left - 2 to box.bottom + 2, box.right + 2 to box.bottom + 2)
		val colors = points.map { (x, y) ->
			val px = x.coerceIn(0, width - 1)
			val py = y.coerceIn(0, height - 1)
			val tile = tiles.first { it.bounds.contains(px, py) }
			tile.bitmap.getPixel(px - tile.bounds.left, py - tile.bounds.top).takeIf { Color.alpha(it) >= 200 } ?: Color.WHITE
		}
		return Color.rgb(colors.map { Color.red(it) }.average().toInt(), colors.map { Color.green(it) }.average().toInt(),
			colors.map { Color.blue(it) }.average().toInt())
	}

	/** Only used for background pages that were never attached to a preview view. */
	fun recycle() = tiles.forEach { it.bitmap.recycle() }

	companion object {
		fun decode(context: Context, uri: Uri): ScanPageImage {
			val size = withInput(context, uri, BitmapDecoderCompat::decodeBounds) ?: throw IOException("Unsupported image")
			val sample = ScanGeometry.sampleSize(size.width, size.height)
			val options = BitmapFactory.Options().apply {
				inSampleSize = sample
				inPreferredConfig = Bitmap.Config.ARGB_8888
			}
			val original = withInput(context, uri) { BitmapFactory.decodeStream(it, null, options) }
				?: if (sample == 1) {
					withInput(context, uri) { BitmapDecoderCompat.decode(it, type = null, isMutable = true) }
				} else throw IOException("Image needs a codec that supports sampled decoding")
			try {
				val tiles = ScanGeometry.bands(original.height).map { band ->
					val bounds = Rect(0, band.top, original.width, band.bottom)
					val bitmap = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888)
					Canvas(bitmap).drawBitmap(original, bounds, Rect(0, 0, bitmap.width, bitmap.height), null)
					Tile(bitmap, bounds)
				}
				return ScanPageImage(original.width, original.height, tiles)
			} finally {
				original.recycle()
			}
		}

		private fun <T> withInput(context: Context, uri: Uri, read: (InputStream) -> T): T = when {
			uri.isZipUri() -> ZipFile(uri.schemeSpecificPart).use { zip ->
				val entry = uri.fragment?.let(zip::getEntry) ?: throw IOException("Missing archive page")
				zip.getInputStream(entry).use(read)
			}
			else -> (context.contentResolver.openInputStream(uri) ?: throw IOException("Missing page image")).use(read)
		}
	}
}
