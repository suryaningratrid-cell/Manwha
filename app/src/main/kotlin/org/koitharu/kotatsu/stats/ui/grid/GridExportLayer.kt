// Adapted from Mochiku (Apache-2.0); see docs/mochiku-port.md for attribution.
package org.koitharu.kotatsu.stats.ui.grid

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.scale
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal class PendingHighResCapture(
    val targetSize: IntSize,
    val recorded: CompletableDeferred<Unit> = CompletableDeferred(),
)

internal class HighResExportController(
    val exportLayer: GraphicsLayer,
) {
    var pendingCapture by mutableStateOf<PendingHighResCapture?>(null)
        private set

    suspend fun captureBitmap(targetWidthPx: Int, targetHeightPx: Int): Bitmap {
        val targetSize = IntSize(targetWidthPx.coerceAtLeast(1), targetHeightPx.coerceAtLeast(1))
        val request = PendingHighResCapture(targetSize)
        pendingCapture = request
        try {
            check(withTimeoutOrNull(5_000L) { request.recorded.await() } != null) { "Grid preview was not drawn" }
        } finally {
            if (pendingCapture === request) {
                pendingCapture = null
            }
        }

        val raw = exportLayer.toImageBitmap().asAndroidBitmap()
        val software = if (raw.config == Bitmap.Config.HARDWARE) {
            raw.copy(Bitmap.Config.ARGB_8888, false) ?: raw
        } else {
            raw
        }
        return withContext(Dispatchers.Default) {
            if (software.width == targetSize.width && software.height == targetSize.height) {
                software
            } else {
                software.scale(targetSize.width, targetSize.height)
            }
        }
    }
}

@Composable
internal fun rememberHighResExportController(): HighResExportController {
    val exportLayer = rememberGraphicsLayer()
    return remember(exportLayer) { HighResExportController(exportLayer) }
}

internal fun calculateHighResExportScale(
    previewSize: Size,
    targetSize: IntSize,
): Pair<Float, Float> {
    val sx = targetSize.width.toFloat() / previewSize.width.coerceAtLeast(1f)
    val sy = targetSize.height.toFloat() / previewSize.height.coerceAtLeast(1f)
    return sx to sy
}

internal fun Modifier.recordHighResExport(
    controller: HighResExportController,
): Modifier = drawWithContent {
    this@drawWithContent.drawContent()
    val request = controller.pendingCapture
    if (request != null && !request.recorded.isCompleted) {
        // Capture preview bounds BEFORE exportLayer.record mutates drawContext.size to targetSize.
        val (sx, sy) = calculateHighResExportScale(size, request.targetSize)
        controller.exportLayer.record(size = request.targetSize) {
            scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
                this@drawWithContent.drawContent()
            }
        }
        request.recorded.complete(Unit)
    }
}
