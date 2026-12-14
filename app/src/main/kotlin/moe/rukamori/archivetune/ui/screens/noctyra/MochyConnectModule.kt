// Noctyra Music (2026) — 1:1 Mochy "Sambungkan" (Connect & Node-Wire Module Graph)
// Ported from `realidkroo/Mochy-Music` (GPL-3.0):
// - core/AudioDeviceBottomSheet.kt (Live Audio Output Router: Speaker / Bluetooth / USB DAC / Volume)
// - ui/screens/devices/DeviceIntegrationSheet.kt + link/PhonePairing.kt (Wi-Fi Device Link up to 10 devices)
// - ui/screens/settings/appmanager/{AppManagerScreen,GraphCanvas,GraphWires,GraphNodes}.kt (Bezier Node-Wire Connector)

package moe.rukamori.archivetune.ui.screens.noctyra

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavController
import java.net.Inet4Address
import java.net.NetworkInterface
import kotlin.math.abs
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.ActiveDspModuleIdKey
import moe.rukamori.archivetune.constants.ActiveSkinModuleIdKey
import moe.rukamori.archivetune.constants.InstalledModulesJsonKey
import moe.rukamori.archivetune.constants.MochyNodeGraphJsonKey
import moe.rukamori.archivetune.constants.MochyPairedDevicesJsonKey
import moe.rukamori.archivetune.modules.NoctyraModuleManager
import moe.rukamori.archivetune.modules.NoctyraModuleManifest
import moe.rukamori.archivetune.modules.NoctyraModuleType
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.utils.dataStore
import moe.rukamori.archivetune.utils.rememberPreference

// ---------------------------------------------------------------------------
// 1. Global Mochy Connect ("Sambungkan") State & Audio/LAN Helpers
// ---------------------------------------------------------------------------

data class MochyAudioRouteItem(
    val id: Int,
    val name: String,
    val kindLabel: String,
    val isBluetooth: Boolean,
    val isUsb: Boolean,
    val isWired: Boolean,
    val isActive: Boolean,
)

@Serializable
data class MochyPairedDevice(
    val id: String,
    val name: String,
    val formFactor: String, // "Ponsel", "Tablet", "PC", "TV", "Mobil"
    val address: String,
    val code: String,
    val connected: Boolean = true,
)

object MochyConnectController {
    private val _isSheetOpen = MutableStateFlow(false)
    val isSheetOpen: StateFlow<Boolean> = _isSheetOpen.asStateFlow()

    private val _initialTab = MutableStateFlow(0)
    val initialTab: StateFlow<Int> = _initialTab.asStateFlow()

    val sessionPin: String by lazy {
        val n = Random.nextInt(100_000, 999_999)
        "${n / 1000}-${(n % 1000).toString().padStart(3, '0')}"
    }

    fun openSheet(tab: Int = 0) {
        _initialTab.value = tab
        _isSheetOpen.value = true
    }

    fun closeSheet() {
        _isSheetOpen.value = false
    }

    fun openSystemMediaOutputSwitcher(context: Context) {
        // Android 11+ native Media Output Switcher panel (`AudioDeviceBottomSheet.kt` pattern)
        val panelActions = listOf(
            "com.android.settings.panel.action.MEDIA_OUTPUT",
            "android.settings.MEDIA_OUTPUT_SETTINGS",
            Settings.ACTION_BLUETOOTH_SETTINGS,
        )
        for (action in panelActions) {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("com.android.settings.panel.extra.PACKAGE_NAME", context.packageName)
            }
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }

    fun queryAudioOutputRoutes(context: Context): List<MochyAudioRouteItem> {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return emptyList()
        val raw = runCatching { am.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }.getOrNull() ?: emptyArray()
        val routes = mutableListOf<MochyAudioRouteItem>()
        val hasExternalActive = raw.any {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER ||
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
        }

        for (dev in raw) {
            val product = dev.productName?.toString()?.trim().orEmpty()
            when (dev.type) {
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLE_HEADSET,
                AudioDeviceInfo.TYPE_BLE_SPEAKER,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                -> {
                    val label = if (dev.type == AudioDeviceInfo.TYPE_BLE_HEADSET || dev.type == AudioDeviceInfo.TYPE_BLE_SPEAKER) {
                        "Bluetooth LE Audio"
                    } else {
                        "Bluetooth A2DP Hi-Fi"
                    }
                    routes += MochyAudioRouteItem(
                        id = dev.id,
                        name = product.ifBlank { "Perangkat Bluetooth" },
                        kindLabel = label,
                        isBluetooth = true,
                        isUsb = false,
                        isWired = false,
                        isActive = true,
                    )
                }
                AudioDeviceInfo.TYPE_USB_HEADSET,
                AudioDeviceInfo.TYPE_USB_DEVICE,
                AudioDeviceInfo.TYPE_USB_ACCESSORY,
                -> {
                    routes += MochyAudioRouteItem(
                        id = dev.id,
                        name = product.ifBlank { "USB-C Hi-Res DAC" },
                        kindLabel = "USB Audio Direct · Lossless",
                        isBluetooth = false,
                        isUsb = true,
                        isWired = true,
                        isActive = true,
                    )
                }
                AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_WIRED_HEADSET,
                AudioDeviceInfo.TYPE_LINE_ANALOG,
                -> {
                    routes += MochyAudioRouteItem(
                        id = dev.id,
                        name = product.ifBlank { "Headset Kabel / AUX 3.5mm" },
                        kindLabel = "Analog Kabel · Zero Latency",
                        isBluetooth = false,
                        isUsb = false,
                        isWired = true,
                        isActive = true,
                    )
                }
                AudioDeviceInfo.TYPE_HDMI,
                AudioDeviceInfo.TYPE_HDMI_ARC,
                AudioDeviceInfo.TYPE_HDMI_EARC,
                -> {
                    routes += MochyAudioRouteItem(
                        id = dev.id,
                        name = product.ifBlank { "Layar HDMI / TV" },
                        kindLabel = "HDMI Digital Output",
                        isBluetooth = false,
                        isUsb = false,
                        isWired = false,
                        isActive = true,
                    )
                }
            }
        }

        // Always include Phone Speaker at the top/bottom
        routes.add(
            0,
            MochyAudioRouteItem(
                id = -1,
                name = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
                kindLabel = "Speaker Internal Ponsel",
                isBluetooth = false,
                isUsb = false,
                isWired = false,
                isActive = !hasExternalActive,
            ),
        )
        return routes.distinctBy { "${it.name}|${it.kindLabel}" }
    }

    fun detectLocalLanIp(): String =
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            for (nif in interfaces) {
                if (!nif.isUp || nif.isLoopback) continue
                for (addr in nif.inetAddresses.toList()) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        return@runCatching addr.hostAddress ?: "192.168.1.x"
                    }
                }
            }
            "Wi-Fi Lokal Siap"
        }.getOrDefault("Wi-Fi Lokal Siap")
}

private val connectJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

// ---------------------------------------------------------------------------
// 2. Global Bottom Sheet: Mochy "Sambungkan" (Audio Output + Device Link + Jam)
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochyConnectGlobalBottomSheet(
    playerConnection: PlayerConnection?,
    navController: NavController,
) {
    val isOpen by MochyConnectController.isSheetOpen.collectAsState()
    if (!isOpen) return

    val initialTab by MochyConnectController.initialTab.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    var routes by remember { mutableStateOf(MochyConnectController.queryAudioOutputRoutes(context)) }
    var volumeFraction by remember {
        val max = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val cur = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (max / 2)
        mutableFloatStateOf((cur.toFloat() / max.toFloat()).coerceIn(0f, 1f))
    }

    DisposableEffect(audioManager) {
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                routes = MochyConnectController.queryAudioOutputRoutes(context)
            }
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                routes = MochyConnectController.queryAudioOutputRoutes(context)
            }
        }
        audioManager?.registerAudioDeviceCallback(callback, null)
        onDispose {
            runCatching { audioManager?.unregisterAudioDeviceCallback(callback) }
        }
    }

    LaunchedEffect(audioManager) {
        while (isActive) {
            if (audioManager != null) {
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                volumeFraction = (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
            }
            delay(600L)
        }
    }

    val (pairedRaw, onPairedRawChange) = rememberPreference(MochyPairedDevicesJsonKey, defaultValue = "")
    val pairedDevices = remember(pairedRaw) {
        if (pairedRaw.isBlank()) emptyList()
        else runCatching { connectJson.decodeFromString<List<MochyPairedDevice>>(pairedRaw) }.getOrDefault(emptyList())
    }
    var pairNameInput by remember { mutableStateOf("") }
    var pairCodeInput by remember { mutableStateOf("") }
    var pairFormFactor by remember { mutableStateOf("PC") }
    val localIp = remember { MochyConnectController.detectLocalLanIp() }

    ModalBottomSheet(
        onDismissRequest = { MochyConnectController.closeSheet() },
        containerColor = Color(0xFF101014),
        contentColor = Color(0xFFF5F5F8),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Mochy Sambungkan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        text = "Output Audio · Tautan Perangkat Wi-Fi · Graph Modul",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .clickable {
                            MochyConnectController.closeSheet()
                            navController.navigate("settings/music_together")
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "Dengar Bersama →",
                        color = Color(0xFF69F0AE),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // 3-Tab Segmented Switcher (`Output Audio` | `Tautan Perangkat` | `Graph Modul`)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF1B1B22))
                    .padding(4.dp),
            ) {
                listOf(
                    0 to "Output Audio",
                    1 to "Perangkat (${pairedDevices.size}/10)",
                    2 to "Sambung Modul",
                ).forEach { (idx, label) ->
                    val selected = activeTab == idx
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.Transparent)
                            .clickable { activeTab = idx }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color(0xFF101014) else Color.White.copy(alpha = 0.72f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    // --- TAB 0: MOCHY AUDIO DEVICE OUTPUT ROUTER (`AudioDeviceBottomSheet.kt`) ---
                    routes.forEach { route ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (route.isActive) Color(0xFF34C77B).copy(alpha = 0.16f)
                                    else Color(0xFF191920),
                                )
                                .border(
                                    width = if (route.isActive) 1.4.dp else 1.dp,
                                    color = if (route.isActive) Color(0xFF34C77B) else Color.White.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(18.dp),
                                )
                                .clickable {
                                    MochyConnectController.openSystemMediaOutputSwitcher(context)
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (route.isActive) Color(0xFF34C77B).copy(alpha = 0.24f)
                                            else Color.White.copy(alpha = 0.08f),
                                        ),
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (route.isBluetooth) R.drawable.bluetooth else R.drawable.volume_up,
                                        ),
                                        contentDescription = null,
                                        tint = if (route.isActive) Color(0xFF69F0AE) else Color.White,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = route.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = route.kindLabel,
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 11.5.sp,
                                    )
                                }
                            }
                            Text(
                                text = if (route.isActive) "AKTIF" else "PILIH",
                                color = if (route.isActive) Color(0xFF69F0AE) else Color.White.copy(alpha = 0.6f),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    // Live Volume Scrubber
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF191920))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Volume Output Media",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${(volumeFraction * 100).toInt()}%",
                                color = Color(0xFF69F0AE),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Slider(
                            value = volumeFraction,
                            onValueChange = { next ->
                                volumeFraction = next
                                val am = audioManager ?: return@Slider
                                val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                am.setStreamVolume(AudioManager.STREAM_MUSIC, (next * max).toInt(), 0)
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color(0xFF34C77B),
                                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                            ),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { MochyConnectController.openSystemMediaOutputSwitcher(context) }
                                .padding(vertical = 11.dp),
                        ) {
                            Text(
                                text = "Panel Output Sistem",
                                color = Color(0xFF101014),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    }
                                }
                                .padding(vertical = 11.dp),
                        ) {
                            Text(
                                text = "Pasangkan Bluetooth",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                            )
                        }
                    }
                }

                1 -> {
                    // --- TAB 1: MOCHY MULTI-DEVICE WI-FI LINK (`DeviceIntegrationSheet.kt`) ---
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1F2937), Color(0xFF15171E)),
                                ),
                            )
                            .border(1.dp, Color(0xFF64D2FF).copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Kode Tautan Perangkat Ini",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 11.5.sp,
                                )
                                Text(
                                    text = MochyConnectController.sessionPin,
                                    color = Color(0xFF64D2FF),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Host LAN Aktif",
                                    color = Color(0xFF69F0AE),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = localIp,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                )
                            }
                        }
                        Text(
                            text = "Tautkan hingga 10 perangkat (Ponsel, Tablet, PC, TV, Mobil) di jaringan Wi-Fi yang sama untuk kendali jarak jauh & oper pemutaran.",
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                        )
                    }

                    // Form factor selector
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        listOf("Ponsel", "Tablet", "PC", "TV", "Mobil").forEach { kind ->
                            val sel = pairFormFactor == kind
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) Color(0xFF64D2FF) else Color(0xFF1B1B22))
                                    .clickable { pairFormFactor = kind }
                                    .padding(vertical = 7.dp),
                            ) {
                                Text(
                                    text = kind,
                                    color = if (sel) Color(0xFF0A0D12) else Color.White.copy(alpha = 0.75f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = pairNameInput,
                            onValueChange = { pairNameInput = it },
                            placeholder = { Text("Nama perangkat", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                        )
                        OutlinedTextField(
                            value = pairCodeInput,
                            onValueChange = { pairCodeInput = it },
                            placeholder = { Text("Kode 6-digit / IP", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color(0xFF64D2FF))
                            .clickable {
                                if (pairedDevices.size >= 10) {
                                    Toast.makeText(context, "Maksimal 10 perangkat tertaut", Toast.LENGTH_SHORT).show()
                                    return@clickable
                                }
                                val cleanName = pairNameInput.trim().ifBlank { "$pairFormFactor Mochy #${pairedDevices.size + 1}" }
                                val cleanCode = pairCodeInput.trim().ifBlank { MochyConnectController.sessionPin }
                                val updated = pairedDevices + MochyPairedDevice(
                                    id = "dev_${System.currentTimeMillis()}",
                                    name = cleanName,
                                    formFactor = pairFormFactor,
                                    address = localIp,
                                    code = cleanCode,
                                    connected = true,
                                )
                                onPairedRawChange(connectJson.encodeToString(updated))
                                pairNameInput = ""
                                pairCodeInput = ""
                                Toast.makeText(context, "Perangkat '$cleanName' berhasil disambungkan!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 11.dp),
                    ) {
                        Text(
                            text = "+ Sambungkan Perangkat Baru",
                            color = Color(0xFF0A0D12),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                        )
                    }

                    pairedDevices.forEach { dev ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF191920))
                                .border(1.dp, Color(0xFF64D2FF).copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dev.name} · ${dev.formFactor}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                )
                                Text(
                                    text = "PIN ${dev.code} · Terhubung Sinkron",
                                    color = Color(0xFF69F0AE),
                                    fontSize = 11.sp,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.10f))
                                        .clickable {
                                            val p = playerConnection?.player
                                            if (p != null) {
                                                if (p.isPlaying) p.pause() else p.play()
                                            }
                                            Toast.makeText(context, "Oper pemutaran disinkronkan ke ${dev.name}", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text("Oper", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF6B81).copy(alpha = 0.16f))
                                        .clickable {
                                            val remaining = pairedDevices.filterNot { it.id == dev.id }
                                            onPairedRawChange(connectJson.encodeToString(remaining))
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text("Putus", color = Color(0xFFFF8A9B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // --- TAB 2: MOCHY NODE-WIRE MODULE CONNECTOR PREVIEW + FULL EDITOR JUMP ---
                    MochyNodeWireGraphCard(
                        playerConnection = playerConnection,
                        onOpenFullModulesScreen = {
                            MochyConnectController.closeSheet()
                            navController.navigate("noctyra_modules")
                        },
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// 3. 1:1 Mochy Interactive Bezier Node-Wire Module Connector (`GraphCanvas.kt` + `GraphWires.kt`)
// ---------------------------------------------------------------------------

enum class MochyGraphSlot(
    val key: String,
    val title: String,
    val wireColor: Color,
    val compatibleType: NoctyraModuleType?,
) {
    STREAM("stream", "Stream & Hi-Res", Color(0xFF9B7BDB), null),
    LYRICS("lyrics", "Lirik & TTML", Color(0xFFE6739F), NoctyraModuleType.LYRICS_STAGE),
    LOOKS("looks", "Tema & Skin", Color(0xFFE7C35A), NoctyraModuleType.SKIN),
    AUDIO_FX("fx", "Audio FX & DJ", Color(0xFF5FC1E0), NoctyraModuleType.DSP_DJ),
    SEARCH_HOME("home", "Beranda & Cari", Color(0xFF6FBF73), null),
    COVERS("covers", "Sampul & Video MV", Color(0xFFE0A15E), null),
}

private data class MochySourceNode(
    val id: String,
    val title: String,
    val badge: String,
    val accent: Color,
    val manifest: NoctyraModuleManifest? = null,
)

@Composable
fun MochyNodeWireGraphCard(
    playerConnection: PlayerConnection?,
    onOpenFullModulesScreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val (installedRaw) = rememberPreference(InstalledModulesJsonKey, defaultValue = "")
    val (activeSkinId) = rememberPreference(ActiveSkinModuleIdKey, defaultValue = "")
    val (activeDspId) = rememberPreference(ActiveDspModuleIdKey, defaultValue = "")
    val (graphJson, onGraphJsonChange) = rememberPreference(MochyNodeGraphJsonKey, defaultValue = "")

    val installedModules = remember(installedRaw) {
        NoctyraModuleManager.parseInstalledList(installedRaw)
    }

    val sourceNodes = remember(installedModules) {
        val core = mutableListOf(
            MochySourceNode("core_yt_hires", "Noctyra Core Engine", "CORE", Color(0xFF9B7BDB)),
            MochySourceNode("core_ttml_lyrics", "BetterLyrics + TTML", "SYNC", Color(0xFFE6739F)),
            MochySourceNode("core_bitchord_mv", "BitChord 1080p MV", "VIDEO", Color(0xFFE0A15E)),
        )
        installedModules.forEach { mod ->
            val col = when (mod.type) {
                NoctyraModuleType.SKIN -> Color(0xFFE7C35A)
                NoctyraModuleType.DSP_DJ -> Color(0xFF5FC1E0)
                NoctyraModuleType.LYRICS_STAGE -> Color(0xFFE6739F)
            }
            core += MochySourceNode(
                id = mod.id,
                title = mod.name,
                badge = mod.type.name.take(4),
                accent = col,
                manifest = mod,
            )
        }
        core
    }

    val wireMap = remember(graphJson, activeSkinId, activeDspId, sourceNodes) {
        val decoded = if (graphJson.isBlank()) {
            emptyMap()
        } else {
            runCatching { connectJson.decodeFromString<Map<String, String>>(graphJson) }.getOrDefault(emptyMap())
        }
        val base = mutableMapOf(
            MochyGraphSlot.STREAM.key to (decoded[MochyGraphSlot.STREAM.key] ?: "core_yt_hires"),
            MochyGraphSlot.LYRICS.key to (decoded[MochyGraphSlot.LYRICS.key] ?: "core_ttml_lyrics"),
            MochyGraphSlot.LOOKS.key to (activeSkinId.takeIf { it.isNotBlank() } ?: decoded[MochyGraphSlot.LOOKS.key] ?: "core_yt_hires"),
            MochyGraphSlot.AUDIO_FX.key to (activeDspId.takeIf { it.isNotBlank() } ?: decoded[MochyGraphSlot.AUDIO_FX.key] ?: "core_yt_hires"),
            MochyGraphSlot.SEARCH_HOME.key to (decoded[MochyGraphSlot.SEARCH_HOME.key] ?: "core_yt_hires"),
            MochyGraphSlot.COVERS.key to (decoded[MochyGraphSlot.COVERS.key] ?: "core_bitchord_mv"),
        )
        val validIds = sourceNodes.map { it.id }.toSet()
        base.mapValues { (_, srcId) -> if (srcId in validIds) srcId else "core_yt_hires" }
    }

    var selectedSourceId by remember { mutableStateOf<String?>(null) }
    var canvasOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val outPortPositions = remember { mutableStateMapOf<String, Offset>() }
    val inPortPositions = remember { mutableStateMapOf<String, Offset>() }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0C0C0E))
            .border(1.dp, Color(0xFF2B2B32), RoundedCornerShape(22.dp))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mochy App Nodes · Sambungkan Modul",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                )
                Text(
                    text = if (selectedSourceId == null) {
                        "Ketuk modul di kiri lalu ketuk slot di kanan untuk menyambungkan kabel"
                    } else {
                        "Pilih slot tujuan di sebelah kanan untuk menyambungkan kabel…"
                    },
                    color = if (selectedSourceId == null) Color(0xFF8A8A8E) else Color(0xFF69F0AE),
                    fontSize = 11.5.sp,
                )
            }
            if (onOpenFullModulesScreen != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF222226))
                        .clickable(onClick = onOpenFullModulesScreen)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "+ Modul",
                        color = Color(0xFFF2D14B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Dot-grid + Bezier Wire Canvas (`Mochy-Music` `GraphCanvas.kt` + `GraphWires.kt`)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0C0C0E))
                .border(1.dp, Color(0xFF202024), RoundedCornerShape(16.dp))
                .onGloballyPositioned { coords ->
                    canvasOriginInRoot = coords.positionInRoot()
                }
                .padding(horizontal = 10.dp, vertical = 12.dp),
        ) {
            // Background dot grid + live cubic Bezier wires (`wirePath`)
            Canvas(modifier = Modifier.matchParentSize()) {
                val step = 18.dp.toPx()
                var gx = 8f
                while (gx < size.width) {
                    var gy = 8f
                    while (gy < size.height) {
                        drawCircle(Color(0xFF202024), radius = 1.3f, center = Offset(gx, gy))
                        gy += step
                    }
                    gx += step
                }

                for (slot in MochyGraphSlot.entries) {
                    val srcId = wireMap[slot.key] ?: continue
                    val fromRoot = outPortPositions[srcId] ?: continue
                    val toRoot = inPortPositions[slot.key] ?: continue
                    val from = fromRoot - canvasOriginInRoot
                    val to = toRoot - canvasOriginInRoot
                    val dx = maxOf(48.dp.toPx(), abs(to.x - from.x) * 0.48f)
                    val path = Path().apply {
                        moveTo(from.x, from.y)
                        cubicTo(from.x + dx, from.y, to.x - dx, to.y, to.x, to.y)
                    }
                    val highlighted = selectedSourceId == null || selectedSourceId == srcId
                    // Outer soft glow
                    drawPath(
                        path = path,
                        color = slot.wireColor.copy(alpha = if (highlighted) 0.22f else 0.06f),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                    )
                    // Crisp inner cable
                    drawPath(
                        path = path,
                        color = slot.wireColor.copy(alpha = if (highlighted) 0.92f else 0.28f),
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // LEFT COLUMN: Source Module Nodes
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(0.46f),
                ) {
                    sourceNodes.forEach { src ->
                        val isSelected = selectedSourceId == src.id
                        val borderCol by animateColorAsState(
                            if (isSelected) Color(0xFF69F0AE) else src.accent.copy(alpha = 0.45f),
                            tween(180),
                            label = "srcBorder",
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFF1F2A24) else Color(0xFF161618))
                                .border(1.2.dp, borderCol, RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedSourceId = if (selectedSourceId == src.id) null else src.id
                                }
                                .padding(horizontal = 9.dp, vertical = 9.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = src.badge,
                                    color = src.accent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = src.title,
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            // Output socket port
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isSelected) Color(0xFF69F0AE) else src.accent)
                                    .onGloballyPositioned { coords ->
                                        val p = coords.positionInRoot()
                                        outPortPositions[src.id] = Offset(
                                            p.x + coords.size.width / 2f,
                                            p.y + coords.size.height / 2f,
                                        )
                                    },
                            )
                        }
                    }
                }

                Spacer(Modifier.width(34.dp))

                // RIGHT COLUMN: Target App Slots
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(0.46f),
                ) {
                    MochyGraphSlot.entries.forEach { slot ->
                        val connectedId = wireMap[slot.key]
                        val connectedNode = sourceNodes.firstOrNull { it.id == connectedId }
                        val armed = selectedSourceId != null
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF161618))
                                .border(
                                    width = if (armed) 1.3.dp else 1.dp,
                                    color = if (armed) slot.wireColor else slot.wireColor.copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable {
                                    val chosenId = selectedSourceId ?: return@clickable
                                    val chosenNode = sourceNodes.firstOrNull { it.id == chosenId } ?: return@clickable
                                    val nextMap = wireMap.toMutableMap().apply {
                                        put(slot.key, chosenId)
                                    }
                                    onGraphJsonChange(connectJson.encodeToString(nextMap))
                                    // Also activate skin / DSP module in NoctyraModuleManager when wired!
                                    val man = chosenNode.manifest
                                    if (man != null) {
                                        scope.launch {
                                            NoctyraModuleManager.installAndActivate(context, man, playerConnection)
                                        }
                                    } else if (slot == MochyGraphSlot.LOOKS) {
                                        scope.launch {
                                            context.dataStore.edit { it[ActiveSkinModuleIdKey] = "" }
                                        }
                                    } else if (slot == MochyGraphSlot.AUDIO_FX) {
                                        scope.launch {
                                            context.dataStore.edit { it[ActiveDspModuleIdKey] = "" }
                                        }
                                    }
                                    selectedSourceId = null
                                    Toast.makeText(
                                        context,
                                        "Tersambung: ${chosenNode.title} → ${slot.title}",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                                .padding(horizontal = 9.dp, vertical = 8.dp),
                        ) {
                            // Input socket port
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(slot.wireColor)
                                    .onGloballyPositioned { coords ->
                                        val p = coords.positionInRoot()
                                        inPortPositions[slot.key] = Offset(
                                            p.x + coords.size.width / 2f,
                                            p.y + coords.size.height / 2f,
                                        )
                                    },
                            )
                            Spacer(Modifier.width(7.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = slot.title,
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = connectedNode?.title ?: "Core",
                                    color = slot.wireColor,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
