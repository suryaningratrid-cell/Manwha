package com.manwha.launcher.ui

import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manwha.launcher.data.CircleGroup
import com.manwha.launcher.data.LauncherApp
import com.manwha.launcher.data.Prefs
import com.manwha.launcher.data.launchApp
import com.manwha.launcher.data.loadLauncherApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Circle-launcher home (original implementation of the audited concept):
 * black home screen of coloured group circles. Tap a circle to open its
 * ring of up to 8 apps; long-press (without moving) a circle to rename /
 * recolour / delete it; long-press and drag a circle onto another to swap
 * them. Clock opens the alarms; bottom bar: dialer / options / camera.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CircleHomeScreen(
    onOpenSettings: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val prefs = remember { Prefs(context) }

    var allApps by remember { mutableStateOf<List<LauncherApp>>(emptyList()) }
    val groups = remember { mutableStateListOf<CircleGroup>() }
    var loaded by remember { mutableStateOf(false) }

    var ringGroupIndex by remember { mutableIntStateOf(-1) }
    var menuGroupIndex by remember { mutableIntStateOf(-1) }
    var menuName by remember { mutableStateOf("") }
    var menuColor by remember { mutableIntStateOf(Prefs.DEFAULT_GROUP_COLOR) }
    var addAppsGroupIndex by remember { mutableIntStateOf(-1) }
    var pickerQuery by remember { mutableStateOf("") }
    var pickerSelected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var ringAppMenu by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var showCreateGroup by remember { mutableStateOf(false) }
    var newGroupName by remember { mutableStateOf("") }

    var dragIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableStateOf(IntOffset.Zero) }
    var dragDistance by remember { mutableFloatStateOf(0f) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun persist() {
        prefs.saveCircleGroups(groups.toList())
    }

    LaunchedEffect(Unit) {
        val loadedApps = withContext(Dispatchers.IO) { loadLauncherApps(context, prefs.monoIcons()) }
        allApps = loadedApps
        val saved = withContext(Dispatchers.IO) { prefs.loadCircleGroups() }
        val initial = saved ?: com.manwha.launcher.data.defaultCircleGroups(loadedApps)
        groups.clear()
        groups.addAll(initial)
        if (saved == null) prefs.saveCircleGroups(initial)
        loaded = true
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
        }
    }

    fun openClock() {
        try {
            context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Exception) {
            val clock = allApps.firstOrNull {
                it.packageName.contains("clock", ignoreCase = true) ||
                    it.packageName.contains("deskclock", ignoreCase = true)
            }
            if (clock != null) launchApp(context, clock)
        }
    }

    fun openDialer() {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Exception) {
            val dialer = allApps.firstOrNull { it.packageName.contains("dialer", ignoreCase = true) }
            if (dialer != null) launchApp(context, dialer)
        }
    }

    fun openCamera() {
        try {
            context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Exception) {
            val camera = allApps.firstOrNull { it.packageName.contains("camera", ignoreCase = true) }
            if (camera != null) launchApp(context, camera)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(nowMillis))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        val columns = 3
        val circleSize = 96.dp
        val topArea = 150.dp
        val rowStep = circleSize + 46.dp

        val centerOf: (Int) -> Pair<Dp, Dp> = { index ->
            val cellW = maxWidth / columns
            val col = index % columns
            val row = index / columns
            Pair(cellW * col + cellW / 2, topArea + rowStep * row + circleSize / 2)
        }

        val dragThresholdPx = with(density) { 24.dp.toPx() }
        val nearThresholdPx = with(density) { 110.dp.toPx() }

        fun handleDragEnd(fromIndex: Int) {
            if (dragDistance < dragThresholdPx) {
                // Long-press without moving: open the group menu.
                val group = groups.getOrNull(fromIndex)
                if (group != null) {
                    menuName = group.name
                    menuColor = group.color
                    menuGroupIndex = fromIndex
                }
                return
            }
            val (fromCx, fromCy) = centerOf(fromIndex)
            val dragCxPx = with(density) { fromCx.toPx() } + dragOffset.x
            val dragCyPx = with(density) { fromCy.toPx() } + dragOffset.y
            var best = -1
            var bestDist = nearThresholdPx
            groups.indices.forEach { other ->
                if (other != fromIndex) {
                    val (cx, cy) = centerOf(other)
                    val dist = hypot(
                        dragCxPx - with(density) { cx.toPx() },
                        dragCyPx - with(density) { cy.toPx() }
                    )
                    if (dist < bestDist) {
                        bestDist = dist
                        best = other
                    }
                }
            }
            if (best >= 0) {
                val tmp = groups[fromIndex]
                groups[fromIndex] = groups[best]
                groups[best] = tmp
                persist()
            }
        }

        // Header: control-center shortcut (top right) + clock (tap = alarms)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable { onOpenControlCenter() }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Kontrol ★", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.clickable { openClock() }.padding(horizontal = 20.dp, vertical = 4.dp)
            )
            Text(dateText, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        }

        if (!loaded) {
            Text("Memuat aplikasi…", color = Color.White, modifier = Modifier.align(Alignment.Center))
        } else if (groups.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Belum ada grup lingkaran.", color = Color.White, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = {
                    newGroupName = ""
                    showCreateGroup = true
                }) { Text("Buat grup pertama") }
            }
        } else {
            groups.forEachIndexed { index, group ->
                val (cx, cy) = centerOf(index)
                val groupApps = group.apps.mapNotNull { flat -> allApps.firstOrNull { it.flat == flat } }
                Column(
                    modifier = Modifier.offset {
                        val baseX = (cx - circleSize / 2).roundToPx()
                        val baseY = (cy - circleSize / 2).roundToPx()
                        val dx = if (index == dragIndex) dragOffset.x else 0
                        val dy = if (index == dragIndex) dragOffset.y else 0
                        IntOffset(baseX + dx, baseY + dy)
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .clip(CircleShape)
                            .background(Color(group.color).copy(alpha = 0.92f))
                            .pointerInput(index) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        dragIndex = index
                                        dragOffset = IntOffset.Zero
                                        dragDistance = 0f
                                    },
                                    onDragEnd = {
                                        handleDragEnd(index)
                                        dragIndex = -1
                                        dragOffset = IntOffset.Zero
                                    },
                                    onDragCancel = {
                                        dragIndex = -1
                                        dragOffset = IntOffset.Zero
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset = IntOffset(
                                            dragOffset.x + amount.x.roundToInt(),
                                            dragOffset.y + amount.y.roundToInt()
                                        )
                                        dragDistance += amount.getDistance()
                                    }
                                )
                            }
                            .clickable { ringGroupIndex = index },
                        contentAlignment = Alignment.Center
                    ) {
                        if (groupApps.isEmpty()) {
                            Text(
                                group.name.take(1).uppercase(Locale.getDefault()),
                                color = Color.White,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                groupApps.take(4).chunked(2).forEach { rowApps ->
                                    Row {
                                        rowApps.forEach { app ->
                                            val bitmap = app.icon
                                            if (bitmap != null) {
                                                Image(
                                                    bitmap = bitmap.asImageBitmap(),
                                                    contentDescription = app.label,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(30.dp).padding(2.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier.size(30.dp).padding(2.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                        .background(Color.White.copy(alpha = 0.25f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(app.label.take(1), color = Color.White, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        text = group.name,
                        color = Color.White,
                        fontSize = 12.sp,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }

            Text(
                text = "+ Grup baru",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 86.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable {
                        newGroupName = ""
                        showCreateGroup = true
                    }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            )
        }

        // Bottom bar: dialer (left) · options (centre) · camera (right)
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(18.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            CircleNavButton("Telepon") { openDialer() }
            CircleNavButton("Opsi") { onOpenSettings() }
            CircleNavButton("Kamera") { openCamera() }
        }

        // ---- Ring overlay for the tapped group ----
        val ringIndex = ringGroupIndex
        if (ringIndex in groups.indices) {
            val group = groups[ringIndex]
            BackHandler { ringGroupIndex = -1 }
            BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Color(0xF2000000))) {
                val centreX = maxWidth / 2
                val centreY = maxHeight / 2
                val ringRadius = minOf(maxWidth, maxHeight) * 0.34f
                val ringApps = group.apps.mapNotNull { flat -> allApps.firstOrNull { it.flat == flat } }.take(8)

                if (ringApps.isNotEmpty()) {
                    ringApps.forEachIndexed { i, app ->
                        val angle = Math.toRadians((-90.0 + 360.0 / ringApps.size * i))
                        val x = centreX + ringRadius * cos(angle).toFloat() - 32.dp
                        val y = centreY + ringRadius * sin(angle).toFloat() - 32.dp
                        Column(
                            modifier = Modifier.offset(x = x, y = y).size(width = 64.dp, height = 80.dp)
                                .combinedClickable(
                                    onClick = {
                                        launchApp(context, app)
                                        ringGroupIndex = -1
                                    },
                                    onLongClick = { ringAppMenu = ringIndex to app.flat }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val bitmap = app.icon
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(58.dp).clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                )
                            } else {
                                Box(
                                    modifier = Modifier.size(58.dp).clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(app.label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                } else {
                    Text(
                        "Grup kosong — tekan lama lingkaran tengah untuk menambah aplikasi.",
                        color = Color.White,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center).padding(top = 120.dp, start = 32.dp, end = 32.dp)
                    )
                }

                // Centre circle: tap to close, long-press to add apps
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(86.dp).clip(CircleShape)
                            .background(Color(group.color))
                            .combinedClickable(
                                onClick = { ringGroupIndex = -1 },
                                onLongClick = {
                                    pickerSelected = emptySet()
                                    pickerQuery = ""
                                    addAppsGroupIndex = ringIndex
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            group.name.take(2).uppercase(Locale.getDefault()),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${group.name} · ${group.apps.size} app",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Text(
                    text = "Ketuk lingkaran tengah untuk kembali · tahan untuk menambah app",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp)
                )
            }
        }
    }

    // ---- Group menu dialog (rename / colour / delete) ----
    val menuIdx = menuGroupIndex
    if (menuIdx in groups.indices) {
        val group = groups[menuIdx]
        AlertDialog(
            onDismissRequest = { menuGroupIndex = -1 },
            title = { Text(group.name) },
            text = {
                Column {
                    OutlinedTextField(
                        value = menuName,
                        onValueChange = { menuName = it },
                        label = { Text("Nama grup") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Warna grup", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                        GROUP_COLORS.forEach { colorInt ->
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape)
                                    .background(Color(colorInt))
                                    .then(
                                        if (menuColor == colorInt) {
                                            Modifier.border(3.dp, Color.White, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { menuColor = colorInt }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "Hapus grup ini",
                        color = Color(0xFFE11D48),
                        fontSize = 15.sp,
                        modifier = Modifier.clickable {
                            groups.removeAt(menuIdx)
                            persist()
                            menuGroupIndex = -1
                            if (ringGroupIndex == menuIdx) ringGroupIndex = -1
                            Toast.makeText(context, "Grup dihapus", Toast.LENGTH_SHORT).show()
                        }.padding(vertical = 8.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val current = groups[menuIdx]
                    groups[menuIdx] = current.copy(
                        name = menuName.ifBlank { current.name },
                        color = menuColor
                    )
                    persist()
                    menuGroupIndex = -1
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { menuGroupIndex = -1 }) { Text("Batal") }
            }
        )
    }

    // ---- Ring-app menu (remove / move to another group) ----
    val ringMenu = ringAppMenu
    if (ringMenu != null) {
        val (fromIdx, flat) = ringMenu
        val app = allApps.firstOrNull { it.flat == flat }
        AlertDialog(
            onDismissRequest = { ringAppMenu = null },
            title = { Text(app?.label ?: "Aplikasi") },
            text = {
                Column {
                    MenuText("Buka aplikasi") {
                        app?.let { launchApp(context, it) }
                        ringGroupIndex = -1
                        ringAppMenu = null
                    }
                    MenuText("Keluarkan dari grup ini") {
                        val g = groups.getOrNull(fromIdx)
                        if (g != null) {
                            g.apps.remove(flat)
                            groups[fromIdx] = g.copy(apps = g.apps)
                            persist()
                        }
                        ringAppMenu = null
                    }
                    if (groups.size > 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Pindah ke grup:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        groups.forEachIndexed { otherIdx, other ->
                            if (otherIdx != fromIdx) {
                                MenuText(other.name) {
                                    val source = groups.getOrNull(fromIdx)
                                    val dest = groups[otherIdx]
                                    if (source != null) {
                                        if (dest.apps.size >= 8) {
                                            Toast.makeText(context, "Grup ${dest.name} sudah berisi 8 app (maks. cincin)", Toast.LENGTH_SHORT).show()
                                        } else {
                                            source.apps.remove(flat)
                                            if (flat !in dest.apps) dest.apps.add(flat)
                                            groups[fromIdx] = source.copy(apps = source.apps)
                                            groups[otherIdx] = dest.copy(apps = dest.apps)
                                            persist()
                                        }
                                    }
                                    ringAppMenu = null
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { ringAppMenu = null }) { Text("Tutup") }
            }
        )
    }

    // ---- Add-apps picker (long-press the ring centre) ----
    val addIdx = addAppsGroupIndex
    if (addIdx in groups.indices) {
        val group = groups[addIdx]
        val remainingSlots = (8 - group.apps.size).coerceAtLeast(0)
        val candidates = allApps.filter {
            it.flat !in group.apps &&
                (pickerQuery.isBlank() || it.label.contains(pickerQuery, ignoreCase = true))
        }
        AlertDialog(
            onDismissRequest = { addAppsGroupIndex = -1 },
            title = { Text("Tambah ke ${group.name}") },
            text = {
                Column {
                    Text(
                        "Cincin menampilkan maks. 8 app. Sisa slot: $remainingSlots",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pickerQuery,
                        onValueChange = { pickerQuery = it },
                        label = { Text("Cari aplikasi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.height(300.dp).fillMaxWidth()) {
                        items(candidates) { app ->
                            val selected = app.flat in pickerSelected
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable {
                                        pickerSelected = if (selected) pickerSelected - app.flat
                                        else pickerSelected + app.flat
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (selected) "☑" else "☐", fontSize = 18.sp)
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(app.label, fontSize = 15.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pickerSelected.isNotEmpty() && remainingSlots > 0,
                    onClick = {
                        val toAdd = pickerSelected.take(remainingSlots)
                        group.apps.addAll(toAdd.filter { it !in group.apps })
                        groups[addIdx] = group.copy(apps = group.apps)
                        persist()
                        pickerSelected = emptySet()
                        addAppsGroupIndex = -1
                    }
                ) { Text("Tambah (${pickerSelected.size})") }
            },
            dismissButton = {
                TextButton(onClick = { addAppsGroupIndex = -1 }) { Text("Batal") }
            }
        )
    }

    // ---- Create-group dialog ----
    if (showCreateGroup) {
        AlertDialog(
            onDismissRequest = { showCreateGroup = false },
            title = { Text("Grup lingkaran baru") },
            text = {
                OutlinedTextField(
                    value = newGroupName,
                    onValueChange = { newGroupName = it },
                    label = { Text("Nama grup") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    groups.add(
                        CircleGroup(
                            name = newGroupName.ifBlank { "Grup ${groups.size + 1}" },
                            color = GROUP_COLORS[groups.size % GROUP_COLORS.size],
                            apps = mutableListOf()
                        )
                    )
                    persist()
                    showCreateGroup = false
                }) { Text("Buat") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGroup = false }) { Text("Batal") }
            }
        )
    }
}

private val GROUP_COLORS: List<Int> = listOf(
    0xFF2563EB.toInt(), 0xFF7C3AED.toInt(), 0xFF059669.toInt(),
    0xFFD97706.toInt(), 0xFFE11D48.toInt(), 0xFF0891B2.toInt()
)

@Composable
private fun CircleNavButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(64.dp).clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MenuText(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 15.sp,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 10.dp)
    )
}
