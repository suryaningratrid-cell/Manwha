package com.manwha.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manwha.launcher.data.IconShape
import com.manwha.launcher.data.IslandMode
import com.manwha.launcher.data.IslandStyle
import com.manwha.launcher.data.LauncherStyle
import com.manwha.launcher.data.Prefs
import com.manwha.launcher.util.canDrawOverlays
import com.manwha.launcher.util.isHomeRoleHeld
import com.manwha.launcher.util.isNotificationAccessGranted
import com.manwha.launcher.util.openHomeSettings
import com.manwha.launcher.util.openNotificationAccessSettings
import com.manwha.launcher.util.openOverlayPermissionSettings

@Composable
fun SettingsScreen(
    style: LauncherStyle,
    onStyleChange: (LauncherStyle) -> Unit,
    islandMode: IslandMode,
    onIslandModeChange: (IslandMode) -> Unit,
    islandStyle: IslandStyle,
    onIslandStyleChange: (IslandStyle) -> Unit,
    circleEnabled: Boolean,
    onCircleEnabledChange: (Boolean) -> Unit,
    starsEnabled: Boolean,
    onStarsEnabledChange: (Boolean) -> Unit,
    accentColorArgb: Int = 0,
    onAccentColorChange: (Int) -> Unit = {},
    iconShape: IconShape = IconShape.SQUIRCLE,
    onIconShapeChange: (IconShape) -> Unit = {},
    showLabels: Boolean = true,
    onShowLabelsChange: (Boolean) -> Unit = {},
    monoIcons: Boolean = false,
    onMonoIconsChange: (Boolean) -> Unit = {},
    onOpenLock: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var refreshTick by remember { mutableStateOf(0) }
    // refreshTick is read so permission statuses recompute when returning here.
    val tick = refreshTick

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                when (style) {
                    LauncherStyle.COLOROS17 -> Color(0xFF07182E)
                    LauncherStyle.COLOROS16 -> Color(0xFF0A1F33)
                    LauncherStyle.ONEUI -> Color(0xFF0B1D33)
                    LauncherStyle.CIRCLE -> Color.Black
                    LauncherStyle.IOS27 -> Color(0xFF0B1026)
                }
            )
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "‹ Kembali",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onBack() }
                    .padding(8.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Pengaturan",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(18.dp))
        SettingsSectionTitle("GAYA LAUNCHER")
        Text(
            text = "Empat launcher dalam satu aplikasi (+1 tema ColorOS lain). Semua implementasi orisinal dari dokumentasi publik resmi — bukan APK/tema proprietary Apple, OPPO, atau Samsung (audit di AUDIT.md).",
            color = Color(0xFFAAB7E8),
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StyleCard(
                modifier = Modifier.weight(1f),
                title = "iOS 27",
                description = "Liquid Glass · squircle · dock kaca",
                selected = style == LauncherStyle.IOS27
            ) { onStyleChange(LauncherStyle.IOS27) }
            StyleCard(
                modifier = Modifier.weight(1f),
                title = "ColorOS 17",
                description = "Living Flow · Living Clock · Fluid glow",
                selected = style == LauncherStyle.COLOROS17
            ) { onStyleChange(LauncherStyle.COLOROS17) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StyleCard(
                modifier = Modifier.weight(1f),
                title = "Circle",
                description = "Layar hitam · grup lingkaran · cincin maks. 8 app",
                selected = style == LauncherStyle.CIRCLE
            ) { onStyleChange(LauncherStyle.CIRCLE) }
            StyleCard(
                modifier = Modifier.weight(1f),
                title = "One UI",
                description = "Kurva & blur · grid standar · kartu widget",
                selected = style == LauncherStyle.ONEUI
            ) { onStyleChange(LauncherStyle.ONEUI) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        StyleCard(
            modifier = Modifier.fillMaxWidth(),
            title = "ColorOS 16 (tema kedua)",
            description = "Palet aksen · bentuk ikon squircle/bulat/lingkaran · label bisa dimatikan",
            selected = style == LauncherStyle.COLOROS16
        ) { onStyleChange(LauncherStyle.COLOROS16) }

        Spacer(modifier = Modifier.height(22.dp))
        SettingsSectionTitle("AKSEN, IKON & LABEL (traits ColorOS 16 / One UI)")
        Text(
            text = "Palet mengikuti wallpaper (API 31+) bila dipilih \"Sistem\", seperti perilaku aksen ColorOS yang diaudit. Bentuk ikon & monokrom berlaku di semua gaya.",
            color = Color(0xFFAAB7E8),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Warna aksen:", color = Color.White, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("Sistem", accentColorArgb == 0) { onAccentColorChange(0) }
            ChoiceChip("Biru", accentColorArgb == 0xFF2563EB.toInt()) { onAccentColorChange(0xFF2563EB.toInt()) }
            ChoiceChip("Mint", accentColorArgb == 0xFF10B981.toInt()) { onAccentColorChange(0xFF10B981.toInt()) }
            ChoiceChip("Violet", accentColorArgb == 0xFF7C3AED.toInt()) { onAccentColorChange(0xFF7C3AED.toInt()) }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("Pink", accentColorArgb == 0xFFEC4899.toInt()) { onAccentColorChange(0xFFEC4899.toInt()) }
            ChoiceChip("Oranye", accentColorArgb == 0xFFF97316.toInt()) { onAccentColorChange(0xFFF97316.toInt()) }
            ChoiceChip("Langit", accentColorArgb == 0xFF38BDF8.toInt()) { onAccentColorChange(0xFF38BDF8.toInt()) }
            ChoiceChip("Netral", accentColorArgb == 0xFF64748B.toInt()) { onAccentColorChange(0xFF64748B.toInt()) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("Bentuk ikon:", color = Color.White, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("Squircle", iconShape == IconShape.SQUIRCLE) { onIconShapeChange(IconShape.SQUIRCLE) }
            ChoiceChip("Rounded", iconShape == IconShape.ROUNDED) { onIconShapeChange(IconShape.ROUNDED) }
            ChoiceChip("Lingkaran", iconShape == IconShape.CIRCLE) { onIconShapeChange(IconShape.CIRCLE) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Label aplikasi", color = Color.White, fontSize = 15.sp)
                Text(
                    "Tampilkan nama di bawah ikon (One UI 7 / ColorOS 16).",
                    color = Color(0xFFAAB7E8),
                    fontSize = 12.sp
                )
            }
            Switch(checked = showLabels, onCheckedChange = onShowLabelsChange)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Ikon monokrom", color = Color.White, fontSize = 15.sp)
                Text(
                    "Semua ikon dibuat hitam-putih (gaya icon pack monokrom ColorOS 16).",
                    color = Color(0xFFAAB7E8),
                    fontSize = 12.sp
                )
            }
            Switch(checked = monoIcons, onCheckedChange = onMonoIconsChange)
        }

        Spacer(modifier = Modifier.height(22.dp))
        SettingsSectionTitle("LAUNCHER UTAMA")
        val homeHeld = remember(tick, style) { isHomeRoleHeld(context) }
        Text(
            text = if (homeHeld) {
                "Manwha Launcher sudah jadi launcher utama (tombol Home membuka aplikasi ini)."
            } else {
                "Aktifkan Manwha sebagai launcher utama supaya tombol Home membuka aplikasi ini."
            },
            color = Color(0xFFAAB7E8),
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (!homeHeld) {
            Button(
                onClick = {
                    openHomeSettings(context)
                    refreshTick++
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Jadikan launcher utama")
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        SettingsSectionTitle("DYNAMIC ISLAND")
        Text(
            text = "Mode island:",
            color = Color.White,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("Popup", islandMode == IslandMode.POPUP) { onIslandModeChange(IslandMode.POPUP); prefs.setIslandMode(IslandMode.POPUP) }
            ChoiceChip("Selalu", islandMode == IslandMode.ALWAYS) { onIslandModeChange(IslandMode.ALWAYS); prefs.setIslandMode(IslandMode.ALWAYS) }
            ChoiceChip("Mati", islandMode == IslandMode.OFF) { onIslandModeChange(IslandMode.OFF); prefs.setIslandMode(IslandMode.OFF) }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "Gaya island:", color = Color.White, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("iOS Hitam", islandStyle == IslandStyle.IOS_BLACK) {
                onIslandStyleChange(IslandStyle.IOS_BLACK); prefs.setIslandStyle(IslandStyle.IOS_BLACK)
            }
            ChoiceChip("Fluid Glow", islandStyle == IslandStyle.FLUID_GLOW) {
                onIslandStyleChange(IslandStyle.FLUID_GLOW); prefs.setIslandStyle(IslandStyle.FLUID_GLOW)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        val notifAccess = remember(tick) { isNotificationAccessGranted(context) }
        val overlayGranted = remember(tick) { canDrawOverlays(context) }
        PermissionRow(
            title = "Notification Access",
            granted = notifAccess,
            description = "Untuk isi notifikasi, badge, dan Dynamic Island."
        ) {
            openNotificationAccessSettings(context)
            refreshTick++
        }
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRow(
            title = "Display over other apps",
            granted = overlayGranted,
            description = "Agar island melayang di atas aplikasi lain dan bubble lingkaran tampil."
        ) {
            openOverlayPermissionSettings(context)
            refreshTick++
        }
        Text(
            text = "Android 13+: bila saklar abu-abu, buka App info → ⋮ → Allow restricted settings.",
            color = Color(0xFF8FA0D8),
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))
        SettingsSectionTitle("LINGKARAN MELAYANG")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tampilkan bola lingkaran", color = Color.White, fontSize = 15.sp)
                Text(
                    "Bola bisa digeser ke mana saja; ketuk untuk membuka menu cincin aplikasi.",
                    color = Color(0xFFAAB7E8),
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = circleEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && !canDrawOverlays(context)) {
                        openOverlayPermissionSettings(context)
                        refreshTick++
                    } else {
                        onCircleEnabledChange(enabled)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        SettingsSectionTitle("CONTROL CENTER")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Animasi bintang Harmony", color = Color.White, fontSize = 15.sp)
                Text(
                    "Langit berbintang berkelip saat Control Center dibuka. Implementasi orisinal (audit: tidak ada kode Harmony di GitHub).",
                    color = Color(0xFFAAB7E8),
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = starsEnabled,
                onCheckedChange = { enabled ->
                    onStarsEnabledChange(enabled)
                    prefs.setStarsEnabled(enabled)
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        SettingsSectionTitle("LAYAR KUNCI GAYA")
        Text(
            "Jam bisa diganti gayanya (ColorOS tipis / iOS tebal / klasik) dari layar ini. Ini overlay di dalam launcher — bukan pengganti kunci sistem.",
            color = Color(0xFFAAB7E8),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onOpenLock, modifier = Modifier.fillMaxWidth()) {
            Text("Pratinjau layar kunci gaya")
        }

        Spacer(modifier = Modifier.height(26.dp))
        Text(
            text = "Manwha Launcher 0.3.0 · Tanpa root · Bukan produk resmi Apple, OPPO, Samsung, atau Huawei.",
            color = Color(0xFF8FA0D8),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        color = Color(0xFF7DD3FC),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun StyleCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Color(0xFF1D4ED8).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(description, color = Color(0xFFC7D2F5), fontSize = 12.sp)
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) Color(0xFF2563EB) else Color.White.copy(alpha = 0.12f))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    description: String,
    onGrantClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$title — ${if (granted) "Aktif" else "Belum aktif"}",
                color = Color.White,
                fontSize = 15.sp
            )
            Text(description, color = Color(0xFFAAB7E8), fontSize = 12.sp)
        }
        if (!granted) {
            Button(onClick = onGrantClick) { Text("Izinkan") }
        }
    }
}
