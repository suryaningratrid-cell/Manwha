// Noctyra Music (2026) — 1:1 Authentic `aarush-io/melo` Home & Glass Studio Experience
// Ported from `aarush-io/melo` (GPL-3.0):
// - in.melo.presentation.screens.HomeScreen
// - in.melo.presentation.components.MeloHomeStyle (MoodArtwork, artworkRim, meloPress)
// - in.melo.presentation.components.ListeningStatusCard
// - in.melo.ui.glass.MeloGlass / MeloSurfaceStyle / MeloGlassTint

package moe.rukamori.archivetune.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import moe.rukamori.archivetune.LocalPlayerAwareWindowInsets
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.AppThemePreset
import moe.rukamori.archivetune.constants.AppThemePresetKey
import moe.rukamori.archivetune.constants.MeloDotMatrixHeaderKey
import moe.rukamori.archivetune.constants.MeloGlassTintKey
import moe.rukamori.archivetune.constants.MeloScrubberStyleKey
import moe.rukamori.archivetune.constants.MeloSurfaceModeKey
import moe.rukamori.archivetune.db.entities.Album
import moe.rukamori.archivetune.db.entities.Artist
import moe.rukamori.archivetune.db.entities.LocalItem
import moe.rukamori.archivetune.db.entities.Playlist
import moe.rukamori.archivetune.db.entities.Song
import moe.rukamori.archivetune.extensions.toMediaItem
import moe.rukamori.archivetune.extensions.togglePlayPause
import moe.rukamori.archivetune.home.HomeAction
import moe.rukamori.archivetune.home.HomeUiState
import moe.rukamori.archivetune.innertube.pages.HomePage
import moe.rukamori.archivetune.models.MediaMetadata
import moe.rukamori.archivetune.models.toMediaMetadata
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.playback.queues.ListQueue
import moe.rukamori.archivetune.ui.component.ExpressivePullToRefreshBox
import moe.rukamori.archivetune.ui.component.MenuState
import moe.rukamori.archivetune.ui.haptics.rememberYumaHaptics
import moe.rukamori.archivetune.ui.menu.SongMenu
import moe.rukamori.archivetune.ui.scaffold.BindHeaderScroll
import moe.rukamori.archivetune.ui.screens.noctyra.MochyConnectController
import moe.rukamori.archivetune.ui.theme.LocalMeloRuntimeConfig
import moe.rukamori.archivetune.ui.theme.MeloDotMatrixFontFamily
import moe.rukamori.archivetune.ui.theme.MeloGlassTintChoice
import moe.rukamori.archivetune.ui.theme.MeloLayout
import moe.rukamori.archivetune.ui.theme.MeloScrubberVisualStyle
import moe.rukamori.archivetune.ui.theme.meloArtworkRim
import moe.rukamori.archivetune.ui.theme.meloControlFill
import moe.rukamori.archivetune.ui.theme.meloGlassSurface
import moe.rukamori.archivetune.ui.theme.meloGroupedSurface
import moe.rukamori.archivetune.ui.theme.meloLabel
import moe.rukamori.archivetune.ui.theme.meloPress
import moe.rukamori.archivetune.ui.theme.meloSecondaryLabel
import moe.rukamori.archivetune.ui.theme.meloSeparator
import moe.rukamori.archivetune.utils.rememberEnumPreference
import moe.rukamori.archivetune.utils.rememberPreference

object MeloStudioSheetController {
    private val _open = MutableStateFlow(false)
    val isOpen: StateFlow<Boolean> = _open.asStateFlow()
    fun open() { _open.value = true }
    fun close() { _open.value = false }
}

private val MeloMoodPalettes = listOf(
    Color(0xFF147A35) to Color(0xFFE2F6A2), // Energy
    Color(0xFF087FAE) to Color(0xFFB4E9FF), // Relax
    Color(0xFF9D5B00) to Color(0xFFFFE8A0), // Feel Good
    Color(0xFFA24313) to Color(0xFFFFD6A4), // Focus
    Color(0xFF39216F) to Color(0xFFC9B6FF), // After Hours
    Color(0xFF0C706B) to Color(0xFFA6F0E6), // Chill
    Color(0xFFA82B68) to Color(0xFFFFB8DC), // Party / Love
    Color(0xFFAA3027) to Color(0xFFFFA690), // Romance / Heartbreak
)

/**
 * Exact 1:1 `MoodArtwork` from `in.melo.presentation.components.MeloHomeStyle`:
 * static vector Bezier diamond / 4-wave / concentric circle cards with paired high-legibility ink.
 */
@Composable
fun MeloGeometricMoodCard(
    title: String,
    index: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (base, ink) = MeloMoodPalettes[index % MeloMoodPalettes.size]
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .width(134.dp)
            .height(78.dp)
            .meloPress(interaction)
            .clip(MeloLayout.CardShape)
            .border(
                width = if (selected) 1.5.dp else MeloLayout.Hairline,
                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.16f),
                shape = MeloLayout.CardShape,
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.linearGradient(
                    listOf(
                        base,
                        base.copy(
                            red = (base.red * 0.55f).coerceIn(0f, 1f),
                            green = (base.green * 0.55f).coerceIn(0f, 1f),
                            blue = (base.blue * 0.70f).coerceIn(0f, 1f),
                        ),
                    ),
                ),
            )
            val cx = size.width * 0.72f
            val cy = size.height * 0.42f
            val r = size.height * 0.40f
            when (index % 3) {
                0 -> {
                    val path = Path().apply {
                        moveTo(cx, cy - r)
                        cubicTo(cx + r * 0.14f, cy - r * 0.14f, cx + r * 0.14f, cy - r * 0.14f, cx + r, cy)
                        cubicTo(cx + r * 0.14f, cy + r * 0.14f, cx + r * 0.14f, cy + r * 0.14f, cx, cy + r)
                        cubicTo(cx - r * 0.14f, cy + r * 0.14f, cx - r * 0.14f, cy + r * 0.14f, cx - r, cy)
                        cubicTo(cx - r * 0.14f, cy - r * 0.14f, cx - r * 0.14f, cy - r * 0.14f, cx, cy - r)
                        close()
                    }
                    drawPath(path, ink.copy(alpha = 0.78f), style = Stroke(1.8.dp.toPx()))
                }
                1 -> repeat(4) { waveIdx ->
                    val shift = (waveIdx - 1.5f) * r * 0.28f
                    val path = Path().apply {
                        moveTo(cx - r, cy + shift)
                        cubicTo(cx - r * 0.4f, cy - r * 0.7f + shift, cx + r * 0.4f, cy + r * 0.7f + shift, cx + r, cy + shift)
                    }
                    drawPath(path, ink.copy(alpha = (0.85f - waveIdx * 0.15f).coerceAtLeast(0.2f)), style = Stroke(1.8.dp.toPx()))
                }
                else -> repeat(4) { ringIdx ->
                    drawCircle(
                        color = ink.copy(alpha = (0.68f - ringIdx * 0.13f).coerceAtLeast(0.16f)),
                        radius = r * (0.30f + ringIdx * 0.24f),
                        center = Offset(cx, cy),
                        style = Stroke(1.6.dp.toPx()),
                    )
                }
            }
        }
        Text(
            text = title,
            color = ink,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MeloAuthenticHomeContent(
    uiState: HomeUiState,
    mediaMetadata: () -> MediaMetadata?,
    isPlaying: () -> Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    scope: CoroutineScope,
    lazyListState: LazyListState,
    onAction: (HomeAction) -> Unit,
    headerScrollConnection: NestedScrollConnection? = null,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberYumaHaptics()
    val colors = MaterialTheme.colorScheme
    val meloConfig = LocalMeloRuntimeConfig.current
    val insetsPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues()
    val layoutDir = LocalLayoutDirection.current
    val currentMeta = mediaMetadata()
    val playing = isPlaying()
    val dialPool: List<LocalItem> = remember(uiState.speedDialItems, uiState.keepListening, uiState.quickPicks) {
        (uiState.speedDialItems + uiState.keepListening + uiState.quickPicks)
            .distinctBy { it.id }
            .take(27)
    }

    BindHeaderScroll(
        connection = headerScrollConnection,
        lazyListState = lazyListState,
        hasCollapsibleHeader = false,
        collapseDistance = 120.dp,
        standardThreshold = 36.dp,
    )

    ExpressivePullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = { onAction(HomeAction.Refresh) },
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        LazyColumn(
            state = lazyListState,
            contentPadding = PaddingValues(
                start = insetsPadding.calculateLeftPadding(layoutDir),
                top = insetsPadding.calculateTopPadding() + 8.dp,
                end = insetsPadding.calculateRightPadding(layoutDir),
                bottom = insetsPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(MeloLayout.Space6),
            modifier = Modifier.fillMaxSize(),
        ) {
            // 0. CHORDPLAY × MELO FULL-APP COMMAND DOCK + CONVX SEASONAL BANNER + 1-TAP THEME/VINYL RIBBON
            item(key = "chordplay_melo_command_dock") {
                moe.rukamori.archivetune.ui.component.ChordPlayMeloHomeCommandDock(
                    navController = navController,
                )
            }

            // 1. MELO LISTENING STATUS HERO CARD (`ListeningStatusCard.kt` + Doto ROND=100)
            item(key = "melo_listening_status") {
                val heroInteraction = remember { MutableInteractionSource() }
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MeloLayout.PageGutter)
                        .meloPress(heroInteraction, pressedScale = 0.985f)
                        .meloGlassSurface(
                            shape = MeloLayout.PanelShape,
                            config = meloConfig,
                            baseSurface = colors.meloGroupedSurface,
                        )
                        .clickable(
                            interactionSource = heroInteraction,
                            indication = null,
                            onClick = {
                                if (currentMeta != null) {
                                    playerConnection.player.togglePlayPause()
                                } else if (uiState.quickPicks.isNotEmpty()) {
                                    playerConnection.playQueue(
                                        ListQueue(
                                            title = "Melo Quick Mix",
                                            items = uiState.quickPicks.shuffled().map { it.toMediaItem() },
                                        ),
                                    )
                                }
                            },
                        )
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (playing) "● LIVE · NOW PLAYING" else "MELO · FOR YOU",
                            fontFamily = MeloDotMatrixFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.8.sp,
                            color = colors.meloSecondaryLabel,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(MeloLayout.PillShape)
                                    .background(colors.meloControlFill)
                                    .clickable { MochyConnectController.openSheet(0) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = "Sambungkan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.meloLabel,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(MeloLayout.PillShape)
                                    .background(colors.meloControlFill)
                                    .clickable { MeloStudioSheetController.open() }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = "Melo Glass ▾",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.meloLabel,
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val artUrl = currentMeta?.thumbnailUrl ?: uiState.quickPicks.firstOrNull()?.song?.thumbnailUrl
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(MeloLayout.ArtHero)
                                .clip(MeloLayout.ArtworkShape)
                                .background(colors.meloControlFill)
                                .meloArtworkRim(MeloLayout.ArtworkShape, glass = true),
                        ) {
                            if (!artUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = artUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.music_note),
                                    contentDescription = null,
                                    tint = colors.meloSecondaryLabel,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentMeta?.title
                                    ?: uiState.quickPicks.firstOrNull()?.song?.title
                                    ?: "Putar Campuran Instan",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.meloLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = currentMeta?.artists?.joinToString(", ") { it.name }
                                    ?: "${uiState.quickPicks.size} lagu pilihan siap diputar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.meloSecondaryLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                        ) {
                            Icon(
                                painter = painterResource(if (playing) R.drawable.pause else R.drawable.play),
                                contentDescription = null,
                                tint = colors.onPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // 2. MELO GEOMETRIC MOOD SHELF (`MoodArtwork` from `MeloHomeStyle.kt`)
            val chips = uiState.homePage?.chips.orEmpty()
            if (chips.isNotEmpty() && uiState.showCategoryChips) {
                item(key = "melo_mood_cards") {
                    Column(verticalArrangement = Arrangement.spacedBy(MeloLayout.HeaderGap)) {
                        MeloSectionHeading(
                            title = "Moods & Suasana",
                            trailingLabel = if (uiState.selectedChip != null) "Reset" else null,
                            onTrailingClick = if (uiState.selectedChip != null) {
                                { onAction(HomeAction.SelectChip(uiState.selectedChip)) }
                            } else {
                                null
                            },
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = MeloLayout.PageGutter),
                            horizontalArrangement = Arrangement.spacedBy(MeloLayout.ItemGap),
                        ) {
                            itemsIndexed(chips, key = { idx, c -> "${c.title}_$idx" }) { idx, chip ->
                                val selected = uiState.selectedChip == chip
                                MeloGeometricMoodCard(
                                    title = chip.title,
                                    index = idx,
                                    selected = selected,
                                    onClick = {
                                        haptics.click()
                                        onAction(HomeAction.SelectChip(chip))
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // 3. MELO 3x3 SPEED DIAL PAGER (`HomeSpeedDial.kt`)
            if (dialPool.isNotEmpty() && uiState.selectedChip == null) {
                item(key = "melo_speed_dial") {
                    val pageCount = ((dialPool.size + 8) / 9).coerceAtLeast(1)
                    val pagerState = rememberPagerState(pageCount = { pageCount })
                    Column(verticalArrangement = Arrangement.spacedBy(MeloLayout.Space3)) {
                        MeloSectionHeading(
                            title = "Speed Dial",
                            subtitle = "Ketuk untuk langsung memutar",
                        )
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = MeloLayout.PageGutter),
                            pageSpacing = 12.dp,
                        ) { page ->
                            val slice = dialPool.drop(page * 9).take(9)
                            Column(verticalArrangement = Arrangement.spacedBy(MeloLayout.ItemGap)) {
                                for (rowIdx in 0 until 3) {
                                    val rowItems = slice.drop(rowIdx * 3).take(3)
                                    if (rowItems.isEmpty()) continue
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(MeloLayout.ItemGap),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        for (colIdx in 0 until 3) {
                                            val item = rowItems.getOrNull(colIdx)
                                            if (item == null) {
                                                Spacer(Modifier.weight(1f))
                                            } else {
                                                MeloSpeedDialTile(
                                                    item = item,
                                                    onClick = {
                                                        haptics.click()
                                                        when (item) {
                                                            is Song -> playerConnection.playQueue(
                                                                ListQueue(
                                                                    title = item.song.title,
                                                                    items = dialPool.filterIsInstance<Song>().map { it.toMediaItem() },
                                                                    startIndex = dialPool.filterIsInstance<Song>().indexOfFirst { it.id == item.id }.coerceAtLeast(0),
                                                                ),
                                                            )
                                                            is Album -> navController.navigate("album/${item.id}")
                                                            is Artist -> navController.navigate("artist/${item.id}")
                                                            is Playlist -> navController.navigate("local_playlist/${item.id}")
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (pageCount > 1) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            ) {
                                repeat(pageCount) { p ->
                                    val active = pagerState.currentPage == p
                                    Box(
                                        modifier = Modifier
                                            .size(if (active) 7.dp else 5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (active) colors.meloLabel else colors.meloSecondaryLabel.copy(alpha = 0.35f),
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. MELO GROUPED QUICK PICKS LIST (`RowMinHeight = 72dp`, `0.5dp` inset hairlines)
            if (uiState.quickPicks.isNotEmpty() && uiState.selectedChip == null) {
                item(key = "melo_quick_picks_grouped") {
                    val picks = uiState.quickPicks.distinctBy { it.id }.take(6)
                    Column(verticalArrangement = Arrangement.spacedBy(MeloLayout.HeaderGap)) {
                        MeloSectionHeading(
                            title = "Pilihan Cepat",
                            trailingLabel = "Putar Semua",
                            onTrailingClick = {
                                playerConnection.playQueue(
                                    ListQueue(
                                        title = "Pilihan Cepat",
                                        items = uiState.quickPicks.map { it.toMediaItem() },
                                    ),
                                )
                            },
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = MeloLayout.PageGutter)
                                .clip(MeloLayout.GroupShape)
                                .background(colors.meloGroupedSurface)
                                .border(MeloLayout.Hairline, colors.meloSeparator, MeloLayout.GroupShape),
                        ) {
                            picks.forEachIndexed { idx, song ->
                                val isCurrent = currentMeta?.id == song.id
                                val rowInteraction = remember { MutableInteractionSource() }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(MeloLayout.RowMinHeight)
                                        .meloPress(rowInteraction, pressedScale = 0.985f)
                                        .combinedClickable(
                                            interactionSource = rowInteraction,
                                            indication = null,
                                            onClick = {
                                                haptics.click()
                                                if (isCurrent) {
                                                    playerConnection.player.togglePlayPause()
                                                } else {
                                                    playerConnection.playQueue(
                                                        ListQueue(
                                                            title = "Pilihan Cepat",
                                                            items = picks.map { it.toMediaItem() },
                                                            startIndex = idx,
                                                        ),
                                                    )
                                                }
                                            },
                                            onLongClick = {
                                                haptics.longPress()
                                                menuState.show {
                                                    SongMenu(
                                                        originalSong = song,
                                                        navController = navController,
                                                        onDismiss = menuState::dismiss,
                                                    )
                                                }
                                            },
                                        )
                                        .padding(horizontal = MeloLayout.PageGutter),
                                ) {
                                    AsyncImage(
                                        model = song.song.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(MeloLayout.ArtList)
                                            .clip(MeloLayout.ArtworkShape)
                                            .background(colors.meloControlFill)
                                            .meloArtworkRim(MeloLayout.ArtworkShape),
                                    )
                                    Spacer(Modifier.width(MeloLayout.RowArtGap))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = song.song.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.meloLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = song.artists.joinToString(", ") { it.name },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.meloSecondaryLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (isCurrent) {
                                        Text(
                                            text = if (playing) "PLAYING" else "PAUSED",
                                            fontFamily = MeloDotMatrixFontFamily,
                                            fontSize = 10.sp,
                                            color = colors.meloLabel,
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.more_vert),
                                            contentDescription = null,
                                            tint = colors.meloSecondaryLabel,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable {
                                                    menuState.show {
                                                        SongMenu(
                                                            originalSong = song,
                                                            navController = navController,
                                                            onDismiss = menuState::dismiss,
                                                        )
                                                    }
                                                },
                                        )
                                    }
                                }
                                if (idx < picks.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = MeloLayout.RowDividerInset),
                                        thickness = MeloLayout.Hairline,
                                        color = colors.meloSeparator,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. YOUTUBE / FEED SHELVES IN MELO STYLE
            val sections: List<HomePage.Section> = uiState.homePage?.sections.orEmpty()
            itemsIndexed(
                items = sections,
                key = { idx, sec -> "melo_sec_${sec.title}_$idx" },
            ) { _, section ->
                Column(verticalArrangement = Arrangement.spacedBy(MeloLayout.HeaderGap)) {
                    MeloSectionHeading(
                        title = section.title,
                        subtitle = section.label,
                        trailingLabel = resolveHomeSectionRoute(section.endpoint)?.let { "Lihat Semua" },
                        onTrailingClick = resolveHomeSectionRoute(section.endpoint)?.let { route ->
                            { navController.navigate(route) }
                        },
                    )
                    HomePageSectionContent(
                        section = section,
                        mediaMetadata = mediaMetadata,
                        isPlaying = isPlaying,
                        navController = navController,
                        playerConnection = playerConnection,
                        menuState = menuState,
                        scope = scope,
                    )
                }
            }
        }
    }
}

@Composable
private fun MeloSectionHeading(
    title: String,
    subtitle: String? = null,
    trailingLabel: String? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MeloLayout.PageGutter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.meloSecondaryLabel,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.meloLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingLabel != null && onTrailingClick != null) {
            Box(
                modifier = Modifier
                    .clip(MeloLayout.PillShape)
                    .background(colors.meloControlFill)
                    .clickable(onClick = onTrailingClick)
                    .padding(horizontal = 11.dp, vertical = 5.dp),
            ) {
                Text(
                    text = trailingLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.meloLabel,
                )
            }
        }
    }
}

@Composable
private fun MeloSpeedDialTile(
    item: LocalItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val thumb = when (item) {
        is Song -> item.song.thumbnailUrl
        is Album -> item.album.thumbnailUrl
        is Artist -> item.artist.thumbnailUrl
        is Playlist -> item.thumbnails.firstOrNull()
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .meloPress(interaction)
            .clip(MeloLayout.CardShape)
            .background(colors.meloGroupedSurface)
            .meloArtworkRim(MeloLayout.CardShape, glass = true)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        if (!thumb.isNullOrBlank()) {
            AsyncImage(
                model = thumb,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)),
                    ),
                )
                .padding(horizontal = 8.dp, vertical = 7.dp),
        ) {
            Text(
                text = item.title,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Melo Glass & Surface Studio Sheet (`Settings → Appearance → App style` from `aarush-io/melo`):
 * Lets users customize Melo's Mode (Monochrome Dark / Daylight Light / Frosted), Surface Material
 * (`Glass`, `Frost`, `Solid`), 8 `MeloGlassTint` washes, `MeloScrubber` style (`Plain`, `Glow`, `Wave`),
 * and `Doto ROND=100` Dot-Matrix Headers live!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeloThemeStudioBottomSheet() {
    val isOpen by MeloStudioSheetController.isOpen.collectAsState()
    if (!isOpen) return

    val colors = MaterialTheme.colorScheme
    val (themePreset, onThemePresetChange) = rememberEnumPreference(AppThemePresetKey, AppThemePreset.MELO)
    val (_, onDeckStyleChange) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.FullPlayerDeckStyleKey,
        moe.rukamori.archivetune.constants.FullPlayerDeckStyle.AUTO_THEME,
    )
    val (_, onMiniStyleChange) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey,
        moe.rukamori.archivetune.constants.MiniPlayerDesignStyle.AUTO_THEME,
    )
    val (_, onFollowThemeChange) = rememberPreference(moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey, true)
    val (_, onLyricsModeChange) = rememberEnumPreference(
        moe.rukamori.archivetune.constants.LyricsAnimationModeKey,
        moe.rukamori.archivetune.constants.LyricsAnimationMode.MELO,
    )
    val (surfaceMode, onSurfaceModeChange) = rememberPreference(MeloSurfaceModeKey, "GLASS")
    val (glassTintRaw, onGlassTintChange) = rememberPreference(MeloGlassTintKey, "song")
    val (scrubberRaw, onScrubberChange) = rememberPreference(MeloScrubberStyleKey, "glow")
    val (dotMatrixHeader, onDotMatrixHeaderChange) = rememberPreference(MeloDotMatrixHeaderKey, true)

    val applyFullMeloPreset: (AppThemePreset) -> Unit = { preset ->
        onThemePresetChange(preset)
        onDeckStyleChange(moe.rukamori.archivetune.constants.FullPlayerDeckStyle.AUTO_THEME)
        onFollowThemeChange(true)
        onMiniStyleChange(moe.rukamori.archivetune.constants.MiniPlayerDesignStyle.AUTO_THEME)
        onLyricsModeChange(moe.rukamori.archivetune.constants.LyricsAnimationMode.MELO)
    }

    ModalBottomSheet(
        onDismissRequest = { MeloStudioSheetController.close() },
        containerColor = colors.meloGroupedSurface,
        contentColor = colors.meloLabel,
        shape = MeloLayout.SheetShape,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "melo studio",
                        fontFamily = MeloDotMatrixFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = colors.meloLabel,
                    )
                    Text(
                        text = "Full Tema Melo (Home · Search · Library · Player · Lyrics)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.meloSecondaryLabel,
                    )
                }
                if (!themePreset.isMeloLook) {
                    Box(
                        modifier = Modifier
                            .clip(MeloLayout.PillShape)
                            .background(colors.primary)
                            .clickable { applyFullMeloPreset(AppThemePreset.MELO) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = "Aktifkan Full Melo",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary,
                        )
                    }
                }
            }

            // 1. Melo Mode (`Monochrome OLED` | `Daylight iOS` | `Frosted 24dp`)
            Text("MODE FULL TEMA MELO", style = MaterialTheme.typography.labelSmall, color = colors.meloSecondaryLabel)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf(
                    AppThemePreset.MELO to "Monochrome",
                    AppThemePreset.MELO_DAYLIGHT to "Daylight",
                    AppThemePreset.MELO_FROST to "Frost 24dp",
                ).forEach { (preset, label) ->
                    val sel = themePreset == preset
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(MeloLayout.PillShape)
                            .background(if (sel) colors.primary else colors.meloControlFill)
                            .clickable { applyFullMeloPreset(preset) }
                            .padding(vertical = 9.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) colors.onPrimary else colors.meloLabel,
                        )
                    }
                }
            }

            // 2. Melo Surface Style (`GLASS` | `FROST` | `SOLID`)
            Text("MATERIAL PERMUKAAN (MELO GLASS)", style = MaterialTheme.typography.labelSmall, color = colors.meloSecondaryLabel)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf("GLASS" to "Liquid Glass", "FROST" to "Frost Blur", "SOLID" to "Solid iOS").forEach { (key, label) ->
                    val sel = surfaceMode.equals(key, ignoreCase = true)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(MeloLayout.PillShape)
                            .background(if (sel) colors.primary else colors.meloControlFill)
                            .clickable { onSurfaceModeChange(key) }
                            .padding(vertical = 9.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) colors.onPrimary else colors.meloLabel,
                        )
                    }
                }
            }

            // 3. Melo Glass Wash Tint (`SONG`, `WHITE`, `BLACK`, `BLUE`, `PURPLE`, `PINK`, `ORANGE`, `GREEN`)
            Text("WARNA BIAS KACA (GLASS TINT)", style = MaterialTheme.typography.labelSmall, color = colors.meloSecondaryLabel)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(MeloGlassTintChoice.entries) { _, choice ->
                    val sel = glassTintRaw.equals(choice.key, ignoreCase = true)
                    val dotColor = choice.swatchArgb?.let { Color(it) } ?: colors.primary
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(MeloLayout.PillShape)
                            .background(if (sel) colors.primary else colors.meloControlFill)
                            .clickable { onGlassTintChange(choice.key) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(0.5.dp, colors.meloSeparator, CircleShape),
                        )
                        Text(
                            text = choice.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sel) colors.onPrimary else colors.meloLabel,
                        )
                    }
                }
            }

            // 4. Melo Scrubber Style (`PLAIN` | `GLOW` | `WAVE`)
            Text("GAYA SCRUBBER PEMUTAR", style = MaterialTheme.typography.labelSmall, color = colors.meloSecondaryLabel)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MeloScrubberVisualStyle.entries.forEach { st ->
                    val sel = scrubberRaw.equals(st.key, ignoreCase = true)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(MeloLayout.PillShape)
                            .background(if (sel) colors.primary else colors.meloControlFill)
                            .clickable { onScrubberChange(st.key) }
                            .padding(vertical = 9.dp),
                    ) {
                        Text(
                            text = st.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (sel) colors.onPrimary else colors.meloLabel,
                        )
                    }
                }
            }

            // 5. Doto ROND=100 Dot-Matrix Header Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Header Dot-Matrix Doto (ROND=100)",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.meloLabel,
                    )
                    Text(
                        text = "Tampilkan logo melo dot-matrix khas di bilah atas Beranda",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.meloSecondaryLabel,
                    )
                }
                Switch(
                    checked = dotMatrixHeader,
                    onCheckedChange = onDotMatrixHeaderChange,
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
