package org.koitharu.kotatsu.reader.ui.scan

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.koitharu.kotatsu.core.util.ext.toZipUri
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(AndroidJUnit4::class)
class ScanPageImageTest {
	@Test fun cropAcrossTileBoundaryPreservesArchivePixels() {
		val context = InstrumentationRegistry.getInstrumentation().targetContext
		val archive = File.createTempFile("scan-panel", ".cbz", context.cacheDir)
		try {
			val original = Bitmap.createBitmap(64, 1600, Bitmap.Config.ARGB_8888)
			try {
				original.eraseColor(Color.RED)
				Canvas(original).drawRect(0f, 1280f, 64f, 1600f, Paint().apply { color = Color.BLUE })
				ZipOutputStream(archive.outputStream()).use { zip ->
					zip.putNextEntry(ZipEntry("001.png"))
					check(original.compress(Bitmap.CompressFormat.PNG, 100, zip))
					zip.closeEntry()
				}
			} finally {
				original.recycle()
			}
			val uri = archive.toZipUri("001.png")
			val page = ScanPageImage.decode(context, uri)
			val crop = page.crop(Rect(4, 1270, 20, 1290))
			try {
				assertEquals(16, crop.width)
				assertEquals(20, crop.height)
				assertEquals(Color.RED, crop.getPixel(0, 9))
				assertEquals(Color.BLUE, crop.getPixel(0, 10))
			} finally {
				crop.recycle()
			}
		} finally {
			archive.delete()
		}
	}
}
