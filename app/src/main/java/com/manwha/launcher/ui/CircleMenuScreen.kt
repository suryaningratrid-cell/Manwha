package com.manwha.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manwha.launcher.data.LauncherApp
import com.manwha.launcher.data.Prefs
import com.manwha.launcher.data.launchApp
import com.manwha.launcher.data.loadLauncherApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

/**
 * Circular launcher menu: installed/favourite apps are arranged on three
 * concentric rings. Drag anywhere to rotate the rings, tap an icon to open
 * it. Original Compose implementation of the draggable-ring concept
 * audited in AUDIT.md (the Java CustomView original is not copied).
 */
@Composable
fun CircleMenuScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<LauncherApp>>(emptyList()) }
    var rotation by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val mono = withContext(Dispatchers.IO) { Prefs(context).monoIcons() }
        val all = withContext(Dispatchers.IO) { loadLauncherApps(context, mono) }
        val favourites = withContext(Dispatchers.IO) { Prefs(context).circleFavorites() }
        apps = if (favourites.isNotEmpty()) {
            val picked = favourites.mapNotNull { flat ->
                all.firstOrNull { it.flat == flat }
            }
            (picked + all.filter { candidate -> picked.none { it.flat == candidate.flat } }).take(24)
        } else {
            all.take(24)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC050510))
    ) {
        val centreX = maxWidth / 2
        val centreY = maxHeight / 2
        val baseRadius = minOf(maxWidth, maxHeight) / 2

        // Rings + rotation drag surface (behind the icons)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        rotation += (dragAmount.x + dragAmount.y) * 0.35f
                    }
                }
        ) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val radii = listOf(0.20f, 0.32f, 0.44f)
            radii.forEachIndexed { index, fraction ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.25f - index * 0.05f),
                    radius = baseRadius.toPx() * fraction,
                    center = c,
                    style = Stroke(width = 2f)
                )
            }
        }

        if (apps.isEmpty()) {
            Text(
                text = "Memuat aplikasi…",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            val rings = listOf(
                apps.take(4) to 0.20f,
                apps.drop(4).take(8) to 0.32f,
                apps.drop(12).take(12) to 0.44f
            )
            rings.forEach { (ringApps, fraction) ->
                ringApps.forEachIndexed { index, app ->
                    if (ringApps.isEmpty()) return@forEachIndexed
                    val angleDeg = rotation + (360f / ringApps.size.coerceAtLeast(1)) * index - 90f
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    val radius = baseRadius * fraction
                    val x = centreX + radius * cos(angleRad).toFloat() - 28.dp
                    val y = centreY + radius * sin(angleRad).toFloat() - 28.dp
                    Column(
                        modifier = Modifier
                            .offset(x = x, y = y)
                            .size(width = 56.dp, height = 68.dp)
                            .clickable {
                                launchApp(context, app)
                                onClose()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val bitmap = app.icon
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = app.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(app.label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = app.label,
                            color = Color.White,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Centre close button
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✕", color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Tutup",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Text(
            text = "Geser untuk memutar cincin · ketuk ikon untuk membuka",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        )
    }
}
