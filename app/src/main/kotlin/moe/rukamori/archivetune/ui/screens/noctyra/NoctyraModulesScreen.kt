/*
 * Noctyra Music v1.8.0 — Installable Modules & Extensions Hub Screen
 * Supports Mochy-style JSON Skins, Liquid Glass / Melo Packs, SimpMusic DJ DSP Packs,
 * Lyrics Stage Packs, File/URL Installation, and QuickJS Stream Addons.
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.ui.screens.noctyra

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.LocalPlayerAwareWindowInsets
import moe.rukamori.archivetune.ui.main.LocalPlayerConnection
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.ActiveDspModuleIdKey
import moe.rukamori.archivetune.constants.ActiveSkinModuleIdKey
import moe.rukamori.archivetune.constants.InstalledModulesJsonKey
import moe.rukamori.archivetune.modules.NoctyraModuleManager
import moe.rukamori.archivetune.modules.NoctyraModuleManifest
import moe.rukamori.archivetune.modules.NoctyraModuleType
import moe.rukamori.archivetune.utils.rememberPreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoctyraModulesScreen(navController: NavController) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()

    val (installedRawJson) = rememberPreference(InstalledModulesJsonKey, defaultValue = "")
    val (activeSkinId) = rememberPreference(ActiveSkinModuleIdKey, defaultValue = "")
    val (activeDspId) = rememberPreference(ActiveDspModuleIdKey, defaultValue = "")

    val installedModules = remember(installedRawJson) {
        NoctyraModuleManager.parseInstalledList(installedRawJson)
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Toko Modul, 1 = Terpasang
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var isImporting by remember { mutableStateOf(false) }

    // File Picker for `.json` / `.noctyra.json` / `.mochy.json` / `.js`
    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val contentResult = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Gagal membaca berkas modul")
                }
            }
            contentResult.onSuccess { text ->
                if (text.trimStart().startsWith("{")) {
                    NoctyraModuleManager.parseModuleFromText(text)
                        .onSuccess { mod ->
                            NoctyraModuleManager.installAndActivate(context, mod, playerConnection)
                            Toast.makeText(context, "Modul '${mod.name}' berhasil dipasang & diaktifkan!", Toast.LENGTH_SHORT).show()
                        }
                        .onFailure { err ->
                            Toast.makeText(context, "Gagal memuat JSON modul: ${err.message}", Toast.LENGTH_LONG).show()
                        }
                } else {
                    // Forward `.js` script hint to QuickJS Audio Addons screen
                    Toast.makeText(context, "Skrip .js terdeteksi — membuka halaman Audio Addons QuickJS", Toast.LENGTH_SHORT).show()
                    navController.navigate("settings/content/audio_addons")
                }
            }.onFailure { err ->
                Toast.makeText(context, "Gagal membuka berkas: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Noctyra Modules & Extensions",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                        )
                        Text(
                            text = "Pasang modul Skin, Liquid Glass, DJ Mix, Lirik & QuickJS",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(painterResource(R.drawable.arrow_back), contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        val bottomInset = LocalPlayerAwareWindowInsets.current
            .only(WindowInsetsSides.Bottom)

        LazyColumn(
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = 120.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(bottomInset),
        ) {
            // Top Action Hero Card: Install from File / URL / QuickJS Addons
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.surfaceContainer,
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                            RoundedCornerShape(22.dp),
                        )
                        .padding(16.dp),
                ) {
                    Text(
                        text = "Pasang Modul Eksternal",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Mendukung berkas .json (format Noctyra & Mochy Skin), tautan URL GitHub Raw, serta skrip ekstensi audio QuickJS (.js).",
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ModuleActionPill(
                            label = "Pilih File (.json)",
                            filled = true,
                            onClick = {
                                fileLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                            },
                            modifier = Modifier.weight(1f),
                        )
                        ModuleActionPill(
                            label = "URL / Tempel JSON",
                            filled = false,
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    ModuleActionPill(
                        label = "⚡ Ekstensi Sumber Audio & Lossless QuickJS (.js) →",
                        filled = false,
                        onClick = { navController.navigate("settings/content/audio_addons") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ModuleActionPill(
                        label = "🔗 Mochy Sambungkan · Output Audio & Tautan Perangkat →",
                        filled = true,
                        onClick = { MochyConnectController.openSheet(0) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Tab Switcher (`Katalog` | `Terpasang` | `Sambungkan Graph`)
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(
                        0 to "Katalog (${NoctyraModuleManager.builtInCatalog.size})",
                        1 to "Terpasang (${installedModules.size})",
                        2 to "Sambungkan",
                    ).forEach { (idx, title) ->
                        val active = selectedTab == idx
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                )
                                .clickable { selectedTab = idx }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                        ) {
                            Text(
                                text = title,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (selectedTab == 2) {
                item {
                    MochyNodeWireGraphCard(
                        playerConnection = playerConnection,
                    )
                }
            }

            val displayedList = when (selectedTab) {
                0 -> NoctyraModuleManager.builtInCatalog
                1 -> installedModules
                else -> emptyList()
            }

            if (selectedTab == 1 && displayedList.isEmpty()) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(28.dp),
                    ) {
                        Text(
                            text = "Belum ada modul terpasang.\nPilih dari tab 'Katalog Siap Pasang' atau impor file .json!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                        )
                    }
                }
            }

            items(displayedList, key = { it.id }) { mod ->
                val isInstalled = installedModules.any { it.id == mod.id }
                val isActive = when (mod.type) {
                    NoctyraModuleType.SKIN -> activeSkinId == mod.id
                    NoctyraModuleType.DSP_DJ -> activeDspId == mod.id
                    NoctyraModuleType.LYRICS_STAGE -> isInstalled
                }
                ModuleCardItem(
                    module = mod,
                    isInstalled = isInstalled,
                    isActive = isActive,
                    onActivateToggle = {
                        scope.launch {
                            if (isActive && mod.type != NoctyraModuleType.LYRICS_STAGE) {
                                NoctyraModuleManager.setModuleActive(context, mod, false, playerConnection)
                                Toast.makeText(context, "Modul '${mod.name}' dinonaktifkan", Toast.LENGTH_SHORT).show()
                            } else {
                                NoctyraModuleManager.installAndActivate(context, mod, playerConnection)
                                Toast.makeText(context, "Modul '${mod.name}' aktif!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onCopyJson = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("NoctyraModule", NoctyraModuleManager.exportModuleJson(mod)))
                        Toast.makeText(context, "Manifest JSON disalin ke papan klip", Toast.LENGTH_SHORT).show()
                    },
                    onUninstall = if (isInstalled) {
                        {
                            scope.launch {
                                NoctyraModuleManager.uninstallModule(context, mod.id, playerConnection)
                                Toast.makeText(context, "Modul dihapus", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else null,
                )
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { if (!isImporting) showImportDialog = false },
            title = { Text("Pasang Modul dari URL / JSON", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Masukkan URL https://... (.json) atau tempel langsung isi JSON modul Noctyra / Mochy Skin:",
                        fontSize = 12.5.sp,
                    )
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        placeholder = { Text("https://... atau {\"name\":\"My Skin\",\"accent\":\"#6CE5FF\"}") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isImporting && importText.isNotBlank(),
                    onClick = {
                        val trimmed = importText.trim()
                        isImporting = true
                        scope.launch {
                            val res = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                                NoctyraModuleManager.fetchModuleFromUrl(trimmed)
                            } else {
                                NoctyraModuleManager.parseModuleFromText(trimmed)
                            }
                            isImporting = false
                            res.onSuccess { mod ->
                                NoctyraModuleManager.installAndActivate(context, mod, playerConnection)
                                showImportDialog = false
                                importText = ""
                                Toast.makeText(context, "Modul '${mod.name}' berhasil dipasang!", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                Toast.makeText(context, "Gagal memasang modul: ${err.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                ) {
                    Text(if (isImporting) "Memasang…" else "Pasang & Aktifkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun ModuleActionPill(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(
                if (filled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            )
            .border(
                width = 1.dp,
                color = if (filled) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Text(
            text = label,
            color = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ModuleCardItem(
    module: NoctyraModuleManifest,
    isInstalled: Boolean,
    isActive: Boolean,
    onActivateToggle: () -> Unit,
    onCopyJson: () -> Unit,
    onUninstall: (() -> Unit)?,
) {
    val accentSwatch = remember(module.primaryHex) {
        NoctyraModuleManager.parseHexColor(module.primaryHex)
    } ?: MaterialTheme.colorScheme.primary
    val bgSwatch = remember(module.backgroundHex) {
        NoctyraModuleManager.parseHexColor(module.backgroundHex)
    } ?: MaterialTheme.colorScheme.surfaceContainerHighest

    val badgeLabel = when (module.type) {
        NoctyraModuleType.SKIN -> "SKIN · UI"
        NoctyraModuleType.DSP_DJ -> "DSP · DJ MIX"
        NoctyraModuleType.LYRICS_STAGE -> "LYRICS STAGE"
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(
                width = if (isActive) 1.4.dp else 0.8.dp,
                color = if (isActive) accentSwatch else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(20.dp),
            )
            .padding(15.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Color Swatch Emblem
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgSwatch)
                    .border(1.5.dp, accentSwatch, RoundedCornerShape(12.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(accentSwatch),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentSwatch.copy(alpha = 0.18f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = badgeLabel,
                            color = accentSwatch,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "v${module.version} · ${module.author}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = module.name,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        Text(
            text = module.description,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isActive) accentSwatch.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.primary,
                    )
                    .border(
                        width = if (isActive) 1.dp else 0.dp,
                        color = if (isActive) accentSwatch else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .clickable(onClick = onActivateToggle)
                    .padding(vertical = 9.dp),
            ) {
                Text(
                    text = when {
                        isActive && module.type != NoctyraModuleType.LYRICS_STAGE -> "✓ Aktif (Ketuk Matikan)"
                        isInstalled -> "Aktifkan Modul"
                        else -> "Pasang & Aktifkan"
                    },
                    color = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onCopyJson)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "JSON",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (onUninstall != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f))
                        .clickable(onClick = onUninstall)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "Hapus",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
