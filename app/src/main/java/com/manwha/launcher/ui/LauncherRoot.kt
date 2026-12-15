package com.manwha.launcher.ui

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manwha.launcher.circle.CircleBubbleService
import com.manwha.launcher.data.IconShape
import com.manwha.launcher.data.IslandMode
import com.manwha.launcher.data.IslandStyle
import com.manwha.launcher.data.LauncherApp
import com.manwha.launcher.data.LauncherStyle
import com.manwha.launcher.data.Prefs
import com.manwha.launcher.data.launchApp
import com.manwha.launcher.data.loadLauncherApps
import com.manwha.launcher.data.openAppInfo
import com.manwha.launcher.data.resolveDockApps
import com.manwha.launcher.data.smartSuggestions
import com.manwha.launcher.data.uninstallApp
import com.manwha.launcher.island.IslandStore
import com.manwha.launcher.util.canDrawOverlays
import com.manwha.launcher.util.homeRoleRequestIntent
import com.manwha.launcher.util.isHomeRoleHeld
import com.manwha.launcher.util.openOverlayPermissionSettings
import com.manwha.launcher.util.resolveAccentColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * One-app launcher root: iOS 27 / ColorOS 17 (Living Flow) home screen,
 * Dynamic Island, draggable circular bubble, starry Control Center.
 * See AUDIT.md for what was ported, what was reimplemented, and why.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherRoot() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }

    var style by remember { mutableStateOf(prefs.style()) }
    var islandMode by remember { mutableStateOf(prefs.islandMode()) }
    var islandStyle by remember { mutableStateOf(prefs.islandStyle()) }
    var circleEnabled by remember { mutableStateOf(prefs.circleEnabled()) }
    var starsEnabled by remember { mutableStateOf(prefs.starsEnabled()) }
    var accentStored by remember { mutableStateOf(prefs.accentColor()) }
    var iconShape by remember { mutableStateOf(prefs.iconShape()) }
    var showLabels by remember { mutableStateOf(prefs.showLabels()) }
    var monoIcons by remember { mutableStateOf(prefs.monoIcons()) }
    val accentResolvedArgb = remember(accentStored) { resolveAccentColor(context, accentStored) }
    val accentColor = Color(accentResolvedArgb)

    var apps by remember { mutableStateOf<List<LauncherApp>>(emptyList()) }
    var dockApps by remember { mutableStateOf<List<LauncherApp>>(emptyList()) }
    var selectedApp by remember { mutableStateOf<LauncherApp?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showControlCenter by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showLibrary by remember { mutableStateOf(false) }
    var showSnapKey by remember { mutableStateOf(false) }
    var showLock by remember { mutableStateOf(false) }
    var onboardDismissed by remember { mutableStateOf(false) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var homeRoleHeld by remember { mutableStateOf(isHomeRoleHeld(context)) }

    val notifications by IslandStore.notifications.collectAsState()
    val badges by IslandStore.badges.collectAsState()
    val lastIslandUpdate by IslandStore.lastUpdateMillis.collectAsState()

    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        homeRoleHeld = isHomeRoleHeld(context)
    }

    fun requestHomeRole() {
        try {
            homeRoleLauncher.launch(homeRoleRequestIntent(context))
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(android.provider.Settings.ACTION_HOME_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                )
            } catch (_: Exception) {
            }
        }
    }

    fun setCircleEnabled(enabled: Boolean) {
        if (enabled && !canDrawOverlays(context)) {
            openOverlayPermissionSettings(context)
            Toast.makeText(context, "Izinkan 'Display over other apps' dulu, lalu aktifkan lagi", Toast.LENGTH_LONG).show()
            return
        }
        circleEnabled = enabled
        prefs.setCircleEnabled(enabled)
        if (enabled) {
            CircleBubbleService.start(context)
        } else {
            CircleBubbleService.stop(context)
        }
    }

    LaunchedEffect(monoIcons) {
        val loaded = withContext(Dispatchers.IO) { loadLauncherApps(context, monoIcons) }
        apps = loaded
        dockApps = withContext(Dispatchers.IO) { resolveDockApps(context, loaded) }
        if (prefs.circleEnabled() && canDrawOverlays(context)) {
            CircleBubbleService.start(context)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
            homeRoleHeld = isHomeRoleHeld(context)
            // Long-press on the floating bubble sends us here with this extra.
            val activity = context as? Activity
            if (activity?.intent?.getBooleanExtra(CircleBubbleService.EXTRA_OPEN_SNAP, false) == true) {
                activity.intent.removeExtra(CircleBubbleService.EXTRA_OPEN_SNAP)
                showSnapKey = true
            }
        }
    }

    BackHandler(
        enabled = showLock || showSnapKey || showControlCenter || showNotifications || showLibrary || showSettings || selectedApp != null
    ) {
        when {
            selectedApp != null -> selectedApp = null
            showLock -> showLock = false
            showSnapKey -> showSnapKey = false
            showControlCenter -> showControlCenter = false
            showNotifications -> showNotifications = false
            showLibrary -> showLibrary = false
            showSettings -> showSettings = false
        }
    }

    val isColorOs17 = style == LauncherStyle.COLOROS17
    val isColorOs16 = style == LauncherStyle.COLOROS16
    val isColorOs = isColorOs17 || isColorOs16
    val isOneUi = style == LauncherStyle.ONEUI
    val columns = 4
    val rowsPerPage = if (isColorOs) 4 else 5
    val pageSize = columns * rowsPerPage
    val pages: List<List<LauncherApp>> = remember(apps, pageSize) {
        if (apps.isEmpty()) listOf(emptyList()) else apps.chunked(pageSize)
    }
    val pagerState = rememberPagerState(initialPage = 0) { pages.size }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        if (isColorOs) {
            SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(nowMillis))
        } else {
            SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(nowMillis))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = when {
                    isColorOs17 -> Brush.verticalGradient(
                        listOf(Color(0xFF0A1633), Color(0xFF123B5C), Color(0xFF071018))
                    )
                    isColorOs16 -> Brush.verticalGradient(
                        listOf(Color(0xFF0A1F33), accentColor.copy(alpha = 0.55f), Color(0xFF071018))
                    )
                    isOneUi -> Brush.verticalGradient(
                        listOf(Color(0xFF0B2A4A), Color(0xFF144A7A), Color(0xFF071527))
                    )
                    else -> Brush.verticalGradient(
                        listOf(Color(0xFF1B1035), Color(0xFF274690), Color(0xFF0B1026))
                    )
                }
            )
    ) {
        if (style == LauncherStyle.CIRCLE) {
            CircleHomeScreen(
                onOpenSettings = { showSettings = true },
                onOpenControlCenter = { showControlCenter = true }
            )
        } else {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // Header: clock block differs per style (iOS bold / ColorOS thin Living Clock)
            if (isColorOs17) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(dateText, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Living Flow",
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            } else if (isColorOs16) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(dateText, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "ColorOS 16 · aksen & bentuk ikon",
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(accentColor.copy(alpha = 0.18f))
                            .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            } else if (isOneUi) {
                Column(modifier = Modifier.padding(start = 24.dp, top = 6.dp)) {
                    Text(dateText, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // One UI-style widget card (official trait: standardised
                    // widget cards with soft curves — implemented originally).
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(12.dp).clip(CircleShape).background(accentColor)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Column {
                            Text("One UI", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Kurva · blur · grid standar",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.padding(start = 24.dp, top = 6.dp)) {
                    Text(dateText, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .clickableCompat { showLibrary = true }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Cari aplikasi", color = Color.White, fontSize = 13.sp)
                    }
                }
            }

            // Onboarding: become the default (utama) launcher
            if (!homeRoleHeld && !onboardDismissed) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(14.dp)
                ) {
                    Text(
                        "Jadikan Manwha launcher utama",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Supaya tombol Home membuka aplikasi ini. Android hanya mengizinkan lewat dialog sistem berikut.",
                        color = Color(0xFFD6DEFA),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { requestHomeRole() }) {
                            Text("Aktifkan launcher utama")
                        }
                        TextButton(onClick = { onboardDismissed = true }) {
                            Text("Nanti", color = Color.White)
                        }
                    }
                }
            }

            // Home pages
            if (apps.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Memuat aplikasi…", color = Color.White)
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { page ->
                    val pageApps = pages.getOrElse(page) { emptyList() }
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.Top
                    ) {
                        if (page == 0 && apps.isNotEmpty()) {
                            val hourOfDay = ((nowMillis / 3600000L) % 24L).toInt()
                            val suggestions = remember(apps, hourOfDay) { smartSuggestions(apps, hourOfDay) }
                            if (suggestions.isNotEmpty()) {
                                Text(
                                    "Untuk kamu · saran saat ini",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    suggestions.forEach { suggApp ->
                                        Column(
                                            modifier = Modifier.size(width = 64.dp, height = 72.dp)
                                                .combinedClickable(
                                                    onClick = { launchApp(context, suggApp) },
                                                    onLongClick = { selectedApp = suggApp }
                                                ),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            val suggBitmap = suggApp.icon
                                            val suggCorner = when (iconShape) {
                                                IconShape.CIRCLE -> RoundedCornerShape(50)
                                                IconShape.ROUNDED -> RoundedCornerShape(9.dp)
                                                IconShape.SQUIRCLE -> RoundedCornerShape(13.dp)
                                            }
                                            if (suggBitmap != null) {
                                                Image(
                                                    bitmap = suggBitmap.asImageBitmap(),
                                                    contentDescription = suggApp.label,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(46.dp)
                                                        .clip(suggCorner)
                                                        .background(Color.White.copy(alpha = 0.14f))
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier.size(46.dp)
                                                        .clip(suggCorner)
                                                        .background(Color.White.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(suggApp.label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            if (showLabels) {
                                                Text(
                                                    suggApp.label,
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(top = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }
                        pageApps.chunked(columns).forEach { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowApps.forEach { app ->
                                    AppIcon(
                                        app = app,
                                        style = style,
                                        badgeCount = badges[app.packageName] ?: 0,
                                        iconShape = iconShape,
                                        accentColorArgb = accentResolvedArgb,
                                        showLabel = showLabels,
                                        modifier = Modifier.weight(1f),
                                        onClick = { launchApp(context, app) },
                                        onLongClick = { selectedApp = app }
                                    )
                                }
                                repeat((columns - rowApps.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Page dots
            if (pages.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    pages.indices.forEach { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == pagerState.currentPage) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == pagerState.currentPage) Color.White
                                    else Color.White.copy(alpha = 0.35f)
                                )
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                    }
                }
            }

            // Dock (floating capsule)
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        when {
                            isColorOs17 -> Color(0xFF1D3A5F).copy(alpha = 0.45f)
                            isColorOs16 -> accentColor.copy(alpha = 0.28f)
                            isOneUi -> Color.White.copy(alpha = 0.18f)
                            else -> Color.White.copy(alpha = 0.16f)
                        }
                    )
                    .then(
                        when {
                            isColorOs -> Modifier.border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(30.dp))
                            isOneUi -> Modifier.border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(30.dp))
                            else -> Modifier
                        }
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    dockApps.forEach { app ->
                        AppIcon(
                            app = app,
                            style = style,
                            badgeCount = badges[app.packageName] ?: 0,
                            iconShape = iconShape,
                            accentColorArgb = accentResolvedArgb,
                            showLabel = false,
                            modifier = Modifier.weight(1f),
                            onClick = { launchApp(context, app) },
                            onLongClick = { selectedApp = app }
                        )
                    }
                }
            }

            // Quick actions (always reachable, no gesture knowledge needed)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAction(label = if (circleEnabled) "Lingkaran: On" else "Lingkaran", modifier = Modifier.weight(1f)) {
                    setCircleEnabled(!circleEnabled)
                }
                QuickAction(label = "Cari", modifier = Modifier.weight(1f)) { showLibrary = true }
                QuickAction(label = "Kontrol ★", modifier = Modifier.weight(1f)) { showControlCenter = true }
                QuickAction(label = "Setelan", modifier = Modifier.weight(1f)) { showSettings = true }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        }

        // Top-edge swipe: left = notifications, right = control center (stars!)
        var dragTotal by remember { mutableFloatStateOf(0f) }
        var dragStartX by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(36.dp)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            dragStartX = offset.x
                            dragTotal = 0f
                        },
                        onVerticalDrag = { change, amount ->
                            change.consume()
                            dragTotal += amount
                        },
                        onDragEnd = {
                            if (dragTotal > 70f) {
                                if (dragStartX > size.width / 2f) {
                                    showControlCenter = true
                                } else {
                                    showNotifications = true
                                }
                            }
                            dragTotal = 0f
                        }
                    )
                }
        )

        // In-launcher Dynamic Island pill (the overlay version shows over other apps)
        val latestNotif = notifications.firstOrNull()
        val showInAppIsland = islandMode != IslandMode.OFF && latestNotif != null && (
            islandMode == IslandMode.ALWAYS ||
                (lastIslandUpdate > 0L && nowMillis - lastIslandUpdate < 5000L)
            )
        if (showInAppIsland && latestNotif != null) {
            val islandText = if (islandMode == IslandMode.ALWAYS && notifications.size > 1) {
                "${notifications.size} notifikasi"
            } else {
                listOf(latestNotif.title, latestNotif.text).filter { it.isNotBlank() }
                    .joinToString(": ").ifBlank { "Notifikasi baru" }.take(48)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 46.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (islandStyle == IslandStyle.FLUID_GLOW) Color(0xE6101830) else Color.Black
                    )
                    .then(
                        if (islandStyle == IslandStyle.FLUID_GLOW) {
                            Modifier.border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickableCompat { showNotifications = true }
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Text(islandText, color = Color.White, fontSize = 14.sp, maxLines = 1)
            }
        }

        // ---- Overlays ----
        AnimatedVisibility(visible = showControlCenter) {
            ControlCenterSheet(
                style = style,
                starsEnabled = starsEnabled,
                accentColorArgb = accentResolvedArgb,
                onDismiss = { showControlCenter = false },
                onOpenSettings = {
                    showControlCenter = false
                    showSettings = true
                },
                onOpenNotifications = {
                    showControlCenter = false
                    showNotifications = true
                },
                onToggleCircle = {
                    setCircleEnabled(!circleEnabled)
                    if (!circleEnabled) showControlCenter = false
                },
                onOpenSnapKey = {
                    showControlCenter = false
                    showSnapKey = true
                },
                onOpenLock = {
                    showControlCenter = false
                    showLock = true
                }
            )
        }

        AnimatedVisibility(visible = showSnapKey) {
            SnapKeySheet(
                onDismiss = { showSnapKey = false },
                onOpenLibrary = { showLibrary = true },
                onOpenControlCenter = { showControlCenter = true },
                onOpenLock = { showLock = true },
                onOpenSettings = { showSettings = true }
            )
        }

        AnimatedVisibility(visible = showLock) {
            LockStyleScreen(onUnlock = { showLock = false })
        }

        AnimatedVisibility(visible = showNotifications) {
            NotificationsSheet(
                onClose = { showNotifications = false },
                onOpenPackage = { packageName ->
                    val target = apps.firstOrNull { it.packageName == packageName }
                    if (target != null) {
                        launchApp(context, target)
                    } else {
                        try {
                            context.packageManager.getLaunchIntentForPackage(packageName)?.let {
                                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(it)
                            }
                        } catch (_: Exception) {
                        }
                    }
                    showNotifications = false
                }
            )
        }

        AnimatedVisibility(visible = showLibrary) {
            AppLibraryScreen(
                apps = apps,
                style = style,
                badges = badges,
                iconShape = iconShape,
                accentColorArgb = accentResolvedArgb,
                showLabels = showLabels,
                onClose = { showLibrary = false },
                onOpen = { app ->
                    launchApp(context, app)
                    showLibrary = false
                },
                onLongClick = { app -> selectedApp = app }
            )
        }

        AnimatedVisibility(visible = showSettings) {
            SettingsScreen(
                style = style,
                onStyleChange = { newStyle ->
                    style = newStyle
                    prefs.setStyle(newStyle)
                },
                islandMode = islandMode,
                onIslandModeChange = { mode -> islandMode = mode },
                islandStyle = islandStyle,
                onIslandStyleChange = { s -> islandStyle = s },
                circleEnabled = circleEnabled,
                onCircleEnabledChange = { enabled -> setCircleEnabled(enabled) },
                starsEnabled = starsEnabled,
                onStarsEnabledChange = { enabled -> starsEnabled = enabled },
                accentColorArgb = accentStored,
                onAccentColorChange = { argb ->
                    accentStored = argb
                    prefs.setAccentColor(argb)
                },
                iconShape = iconShape,
                onIconShapeChange = { shape ->
                    iconShape = shape
                    prefs.setIconShape(shape)
                },
                showLabels = showLabels,
                onShowLabelsChange = { show ->
                    showLabels = show
                    prefs.setShowLabels(show)
                },
                monoIcons = monoIcons,
                onMonoIconsChange = { enabled ->
                    monoIcons = enabled
                    prefs.setMonoIcons(enabled)
                },
                onOpenLock = { showLock = true },
                onBack = { showSettings = false }
            )
        }
    }

    // Long-press app menu
    val menuApp = selectedApp
    if (menuApp != null) {
        AlertDialog(
            onDismissRequest = { selectedApp = null },
            title = { Text(menuApp.label) },
            text = {
                Column {
                    MenuRow("Buka aplikasi") {
                        launchApp(context, menuApp)
                        selectedApp = null
                    }
                    MenuRow("Info aplikasi") {
                        openAppInfo(context, menuApp.packageName)
                        selectedApp = null
                    }
                    MenuRow("Tambah ke Lingkaran") {
                        prefs.addCircleFavorite(menuApp.flat)
                        Toast.makeText(context, "${menuApp.label} ditambah ke menu lingkaran", Toast.LENGTH_SHORT).show()
                        selectedApp = null
                    }
                    MenuRow("Hapus instalasi") {
                        uninstallApp(context, menuApp.packageName)
                        selectedApp = null
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedApp = null }) { Text("Tutup") }
            }
        )
    }
}

@Composable
private fun MenuRow(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clickableCompat(onClick = onClick)
            .padding(vertical = 12.dp)
    )
}

@Composable
private fun QuickAction(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .clickableCompat(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** Small clickable helper kept dependency-free (no ripple surprises on the launcher). */
private fun Modifier.clickableCompat(onClick: () -> Unit): Modifier =
    this.then(
        Modifier.combinedClickableCompat(click = onClick)
    )

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.combinedClickableCompat(click: () -> Unit): Modifier =
    combinedClickable(onClick = click)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppIcon(
    app: LauncherApp,
    style: LauncherStyle,
    badgeCount: Int,
    iconShape: IconShape = IconShape.SQUIRCLE,
    accentColorArgb: Int = 0xFF38BDF8.toInt(),
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val isColorOs17 = style == LauncherStyle.COLOROS17
    val isColorOs16 = style == LauncherStyle.COLOROS16
    val isColorOs = isColorOs17 || isColorOs16

    // Flexible Feedback (ColorOS): stronger squash; iOS/One UI: subtle press.
    val targetScale = when {
        !pressed -> 1f
        isColorOs17 -> 0.82f
        isColorOs16 -> 0.88f
        else -> 0.92f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = if (isColorOs) Spring.DampingRatioMediumBouncy else Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "iconScale"
    )

    val cornerShape = when (iconShape) {
        IconShape.CIRCLE -> RoundedCornerShape(50)
        IconShape.ROUNDED -> RoundedCornerShape(18)
        IconShape.SQUIRCLE -> RoundedCornerShape(if (isColorOs) 30 else 26)
    }

    Column(
        modifier = modifier
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            val bitmap = app.icon
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(cornerShape)
                        .background(
                            if (isColorOs) {
                                Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.20f),
                                        Color(accentColorArgb).copy(alpha = 0.12f)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(Color.Transparent, Color.Transparent)
                                )
                            }
                        )
                        .then(
                            if (isColorOs) {
                                Modifier.border(1.dp, Color(accentColorArgb).copy(alpha = 0.45f), cornerShape)
                            } else {
                                Modifier
                            }
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(cornerShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(app.label.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                }
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE11D48)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        if (showLabel) {
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.55f), offset = androidx.compose.ui.geometry.Offset(1f, 1f), blurRadius = 4f)
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun AppLibraryScreen(
    apps: List<LauncherApp>,
    style: LauncherStyle,
    badges: Map<String, Int>,
    iconShape: IconShape = IconShape.SQUIRCLE,
    accentColorArgb: Int = 0xFF38BDF8.toInt(),
    showLabels: Boolean = true,
    onClose: () -> Unit,
    onOpen: (LauncherApp) -> Unit,
    onLongClick: (LauncherApp) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) apps else apps.filter { it.label.lowercase(Locale.getDefault()).contains(q) }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF20B1026))
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹ Kembali",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.clickableCompat(onClick = onClose).padding(8.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text("App Library", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cari aplikasi") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = Color(0xFF7DD3FC),
                unfocusedLabelColor = Color(0xFFAAB7E8),
                focusedContainerColor = Color.White.copy(alpha = 0.08f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                focusedBorderColor = Color(0xFF7DD3FC),
                unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (filtered.isEmpty()) {
            Text("Tidak ada aplikasi yang cocok.", color = Color(0xFFAAB7E8), fontSize = 14.sp)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered) { app ->
                    AppIcon(
                        app = app,
                        style = style,
                        badgeCount = badges[app.packageName] ?: 0,
                        iconShape = iconShape,
                        accentColorArgb = accentColorArgb,
                        showLabel = showLabels,
                        onClick = { onOpen(app) },
                        onLongClick = { onLongClick(app) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsSheet(
    onClose: () -> Unit,
    onOpenPackage: (String) -> Unit
) {
    val notifications by IslandStore.notifications.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF20B1026))
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹ Kembali",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.clickableCompat(onClick = onClose).padding(8.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text("Notifikasi", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(14.dp))
        if (notifications.isEmpty()) {
            Text(
                "Belum ada notifikasi. Aktifkan Notification Access di Pengaturan agar daftar ini terisi.",
                color = Color(0xFFAAB7E8),
                fontSize = 14.sp
            )
        } else {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                notifications.take(30).forEach { notif ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.09f))
                            .clickableCompat { onOpenPackage(notif.packageName) }
                            .padding(14.dp)
                    ) {
                        Text(
                            text = listOf(notif.title, notif.text).filter { it.isNotBlank() }
                                .joinToString(": ").ifBlank { notif.packageName },
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(notif.packageName, color = Color(0xFF8FA0D8), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
