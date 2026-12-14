package com.manwha.launcher.ui

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manwha.launcher.circle.CircleMenuActivity
import com.manwha.launcher.data.Prefs
import com.manwha.launcher.data.batteryPercent
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Software "Snap Key" quick-action sheet.
 *
 * Audit note (AUDIT.md addendum): the repo that claims Snap Key triggers
 * (Feenna0ss/Coloros-17-launcher-for-any-android) contains only a README —
 * no code exists to port, and no third-party Android app can intercept a
 * physical hardware key. This is therefore an original software button
 * (also reachable by long-pressing the floating circle bubble) that runs
 * the same kinds of one-tap shortcuts.
 */
@Composable
fun SnapKeySheet(
    onDismiss: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLock: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var torchOn by remember { mutableStateOf(false) }

    fun openCamera() {
        try {
            context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Exception) {
            Toast.makeText(context, "Kamera tidak tersedia", Toast.LENGTH_SHORT).show()
        }
        onDismiss()
    }

    fun openCircleMenu() {
        try {
            context.startActivity(Intent(context, CircleMenuActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Exception) {
        }
        onDismiss()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xCC050510)).statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Snap Key", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(
                "Trigger cepat perangkat lunak · tahan bola lingkaran untuk membuka ini",
                color = Color(0xFFAAB7E8),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )
            SnapActionRow(
                first = "Kamera" to { openCamera() },
                second = "Senter" to {
                    torchOn = toggleTorch(context, torchOn)
                    Toast.makeText(context, if (torchOn) "Senter menyala" else "Senter mati", Toast.LENGTH_SHORT).show()
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SnapActionRow(
                first = "Lingkaran" to { openCircleMenu() },
                second = "Cari Aplikasi" to { onDismiss(); onOpenLibrary() }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SnapActionRow(
                first = "Kontrol ★" to { onDismiss(); onOpenControlCenter() },
                second = "Layar Kunci" to { onDismiss(); onOpenLock() }
            )
            Spacer(modifier = Modifier.height(12.dp))
            SnapActionRow(
                first = "Pengaturan" to { onDismiss(); onOpenSettings() },
                second = "Tutup" to { onDismiss() }
            )
        }
    }
}

@Composable
private fun SnapActionRow(first: Pair<String, () -> Unit>, second: Pair<String, () -> Unit>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SnapButton(label = first.first, modifier = Modifier.weight(1f), onClick = first.second)
        SnapButton(label = second.first, modifier = Modifier.weight(1f), onClick = second.second)
    }
}

@Composable
private fun SnapButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.4f), RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun toggleTorch(context: Context, currentlyOn: Boolean): Boolean {
    return try {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return currentlyOn
        val newState = !currentlyOn
        cameraManager.setTorchMode(cameraId, newState)
        newState
    } catch (_: Exception) {
        currentlyOn
    }
}

/**
 * In-launcher lock-screen-style overlay with switchable clocks and widgets
 * (the "custom lock screen clocks & widgets" concept from the audit).
 *
 * Honest limitation: Android owns the real secure lock screen — a normal
 * app cannot replace it. This is a launcher-internal lock overlay only
 * (swipe up or tap "Buka kunci" to dismiss); it does not bypass any PIN,
 * pattern, or biometric.
 */
@Composable
fun LockStyleScreen(onUnlock: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var clockStyle by remember { mutableStateOf(prefs.lockClockStyle()) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var dragTotal by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(nowMillis))
    }
    val battery = remember(nowMillis) { batteryPercent(context) }

    fun cycleClockStyle() {
        clockStyle = (clockStyle + 1) % 3
        prefs.setLockClockStyle(clockStyle)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1633), Color(0xFF123B5C), Color(0xFF050816))
                )
            )
            .statusBarsPadding()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onVerticalDrag = { change, amount ->
                        change.consume()
                        dragTotal += amount
                    },
                    onDragEnd = {
                        if (dragTotal < -90f) onUnlock()
                        dragTotal = 0f
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Ketuk jam untuk ganti gaya",
                color = Color(0xFFAAB7E8),
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            when (clockStyle) {
                0 -> {
                    // ColorOS-style: oversized thin clock
                    Text(dateText, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontSize = 76.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 3.sp,
                        modifier = Modifier.clickable { cycleClockStyle() }
                    )
                }
                1 -> {
                    // iOS-style: bold clock in a glass card
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { cycleClockStyle() }
                            .padding(horizontal = 28.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(timeText, color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
                        Text(dateText, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    }
                }
                else -> {
                    // Classic centred clock with a luminous underline
                    Text(timeText, color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { cycleClockStyle() })
                    Box(
                        modifier = Modifier.height(3.dp).fillMaxWidth(0.35f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF7DD3FC))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(dateText, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                }
            }
            val styleName = when (clockStyle) {
                0 -> "Gaya: ColorOS tipis"
                1 -> "Gaya: iOS tebal"
                else -> "Gaya: Klasik"
            }
            Text(styleName, color = Color(0xFF7DD3FC), fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))

            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LockWidgetCard(
                    modifier = Modifier.weight(1f),
                    title = "Baterai",
                    value = if (battery >= 0) "$battery%" else "—"
                )
                LockWidgetCard(
                    modifier = Modifier.weight(1f),
                    title = "Tanggal",
                    value = SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(nowMillis))
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LockShortcut(label = "Telepon") {
                    try {
                        context.startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:")).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                    } catch (_: Exception) {
                    }
                }
                LockShortcut(label = "Kamera") {
                    try {
                        context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                    } catch (_: Exception) {
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                "Geser ke atas untuk membuka",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable { onUnlock() }
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "Layar kunci gaya di dalam launcher — kunci sistem asli tetap berlaku.",
                color = Color(0xFF8FA0D8),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun LockWidgetCard(modifier: Modifier = Modifier, title: String, value: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .padding(16.dp)
    ) {
        Text(title, color = Color(0xFFB9C8F5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LockShortcut(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
