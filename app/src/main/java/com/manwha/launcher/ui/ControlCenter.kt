package com.manwha.launcher.ui

import android.app.Activity
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manwha.launcher.data.LauncherStyle
import com.manwha.launcher.island.IslandStore
import com.manwha.launcher.util.animatorDurationScale
import com.manwha.launcher.util.openSystemSettings

/**
 * Control Center with a HarmonyOS-inspired starry-sky animated background
 * (original Canvas implementation — see ui/StarfieldCanvas.kt and AUDIT.md).
 * Direct Wi-Fi/Bluetooth/airplane toggles are blocked for normal apps on
 * modern Android, so those tiles open the matching system panel.
 */
@Composable
fun ControlCenterSheet(
    style: LauncherStyle,
    starsEnabled: Boolean,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onToggleCircle: () -> Unit,
    onOpenSnapKey: () -> Unit,
    onOpenLock: () -> Unit,
    accentColorArgb: Int = 0xFF38BDF8.toInt()
) {
    val context = LocalContext.current
    val notifications by IslandStore.notifications.collectAsState()
    val latest = notifications.firstOrNull()

    val reduceMotion = animatorDurationScale(context) <= 0f
    val showStars = starsEnabled && !reduceMotion

    var torchOn by remember { mutableStateOf(false) }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var volume by remember {
        mutableFloatStateOf(
            runCatching {
                audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() /
                    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat()
            }.getOrDefault(0.5f)
        )
    }
    var brightness by remember { mutableFloatStateOf(0.7f) }

    fun setWindowBrightness(value: Float) {
        val activity = context as? Activity ?: return
        val params = activity.window.attributes
        params.screenBrightness = value.coerceIn(0.01f, 1f)
        activity.window.attributes = params
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Starry night gradient + animated stars (HarmonyOS-inspired concept)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF050816), Color(0xFF0B1230), Color(0xFF101A3E))
                    )
                )
        )
        StarfieldCanvas(modifier = Modifier.fillMaxSize(), enabled = showStars)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Control Center",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (style) {
                            LauncherStyle.COLOROS17 -> "Living Flow · Luminous"
                            LauncherStyle.COLOROS16 -> "ColorOS 16 · Aksen & ikon"
                            LauncherStyle.ONEUI -> "One UI · Kurva & blur"
                            else -> "Manwha · Glass"
                        },
                        color = Color(0xFFB9C8F5),
                        fontSize = 13.sp
                    )
                }
                CircleButton(label = "Tutup") { onDismiss() }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Connectivity cluster
            ControlCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ToggleCircle(label = "Wi-Fi", style = style) {
                        openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS)
                    }
                    ToggleCircle(label = "Bluetooth", style = style) {
                        openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)
                    }
                    ToggleCircle(label = "Pesawat", style = style) {
                        openSystemSettings(context, "android.settings.AIRPLANE_MODE_SETTINGS")
                    }
                    ToggleCircle(label = "Fokus", style = style) {
                        openSystemSettings(context, Settings.ACTION_SOUND_SETTINGS)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ToggleCircle(
                        label = if (torchOn) "Senter: Nyala" else "Senter",
                        active = torchOn,
                        style = style,
                        accentColorArgb = accentColorArgb
                    ) {
                        torchOn = toggleTorch(context, torchOn)
                    }
                    ToggleCircle(label = "Lingkaran", style = style) { onToggleCircle() }
                    ToggleCircle(label = "Notifikasi", style = style) { onOpenNotifications() }
                    ToggleCircle(label = "Setelan", style = style) { onOpenSettings() }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ToggleCircle(label = "Snap Key", style = style) { onOpenSnapKey() }
                    ToggleCircle(label = "Kunci", style = style) { onOpenLock() }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Latest notification / Dynamic Island card
            ControlCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Dynamic Island",
                    color = Color(0xFFB9C8F5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (latest == null) {
                    Text(text = "Tidak ada notifikasi aktif.", color = Color.White, fontSize = 15.sp)
                } else {
                    Text(
                        text = listOf(latest.title, latest.text).filter { it.isNotBlank() }
                            .joinToString(": ").ifBlank { "Notifikasi" },
                        color = Color.White,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "dari ${latest.packageName} · ${notifications.size} aktif",
                        color = Color(0xFF93A6DE),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Volume + brightness sliders
            ControlCard(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Volume", color = Color.White, fontSize = 14.sp)
                Slider(
                    value = volume.coerceIn(0f, 1f),
                    onValueChange = { newValue ->
                        volume = newValue
                        runCatching {
                            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                            audioManager.setStreamVolume(
                                AudioManager.STREAM_MUSIC,
                                (newValue * max).toInt().coerceIn(0, max),
                                0
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Kecerahan jendela launcher", color = Color.White, fontSize = 14.sp)
                Slider(
                    value = brightness,
                    onValueChange = { newValue ->
                        brightness = newValue
                        setWindowBrightness(newValue)
                    }
                )
                Text(
                    text = "Kecerahan sistem berlaku global bila kamu memberi izin \"Ubah setelan sistem\" di Pengaturan sistem.",
                    color = Color(0xFF93A6DE),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = if (showStars) {
                    "Animasi bintang: aktif — latar langit malam gaya HarmonyOS (implementasi orisinal)."
                } else {
                    "Animasi bintang: mati (setelan atau kurangi gerak sistem)."
                },
                color = Color(0xFF93A6DE),
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ControlCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun CircleButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.18f))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Flexible Feedback (ColorOS 17 term): in ColorOS style the tile compresses
 * and springs back on press; in iOS style the press effect stays subtle.
 */
@Composable
private fun ToggleCircle(
    label: String,
    active: Boolean = false,
    style: LauncherStyle,
    accentColorArgb: Int = 0xFF38BDF8.toInt(),
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val targetScale = when {
        !pressed -> 1f
        style == LauncherStyle.COLOROS17 -> 0.84f
        else -> 0.94f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = if (style == LauncherStyle.COLOROS17) Spring.DampingRatioMediumBouncy else Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "toggleScale"
    )
    Box(
        modifier = Modifier
            .size(62.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(
                if (active) Color(accentColorArgb).copy(alpha = 0.85f)
                else if (style == LauncherStyle.COLOROS17) Color(0xFF1E3A5F).copy(alpha = 0.75f)
                else Color.White.copy(alpha = 0.16f)
            )
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2
        )
    }
}

private fun toggleTorch(context: Context, currentlyOn: Boolean): Boolean {
    return try {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            val hasFlash = cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE)
            hasFlash == true
        }
        if (cameraId == null) throw IllegalStateException("no flash")
        val newState = !currentlyOn
        cameraManager.setTorchMode(cameraId, newState)
        newState
    } catch (_: Exception) {
        Toast.makeText(context, "Senter tidak tersedia di HP ini", Toast.LENGTH_SHORT).show()
        currentlyOn
    }
}
