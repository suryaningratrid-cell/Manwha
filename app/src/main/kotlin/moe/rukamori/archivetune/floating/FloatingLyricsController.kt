/*
 * Noctyra Music — System-Wide Floating Lyrics & Dynamic Island Overlay Controller
 * Coordinates `FloatingLyricsService` + `DynamicIslandOverlayService` directly from `MusicService`
 * so both overlays stay 100% responsive outside the app, update animated lyrics on every track change,
 * and support instant 1-tap track switching (`⏮`, `⏯`, `⏭`).
 */

package moe.rukamori.archivetune.floating

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import moe.rukamori.archivetune.MainActivity
import moe.rukamori.archivetune.constants.BitChordDynamicIslandMode
import moe.rukamori.archivetune.constants.BitChordDynamicIslandModeKey
import moe.rukamori.archivetune.constants.DynamicIslandPosXKey
import moe.rukamori.archivetune.constants.DynamicIslandPosYKey
import moe.rukamori.archivetune.constants.FloatingLyricsEnabledKey
import moe.rukamori.archivetune.constants.FloatingLyricsFontScaleKey
import moe.rukamori.archivetune.constants.FloatingLyricsPillCollapsedKey
import moe.rukamori.archivetune.constants.FloatingLyricsPosXKey
import moe.rukamori.archivetune.constants.FloatingLyricsPosYKey
import moe.rukamori.archivetune.constants.FloatingLyricsShowInAppKey
import moe.rukamori.archivetune.constants.FloatingLyricsStyle
import moe.rukamori.archivetune.constants.FloatingLyricsStyleKey
import moe.rukamori.archivetune.constants.FloatingLyricsTouchLockKey
import moe.rukamori.archivetune.constants.LastVibrantColorKey
import moe.rukamori.archivetune.db.MusicDatabase
import moe.rukamori.archivetune.db.entities.LyricsEntity
import moe.rukamori.archivetune.lyrics.LyricsHelper
import moe.rukamori.archivetune.lyrics.model.LyricsEntry
import moe.rukamori.archivetune.lyrics.parsing.LrcParser
import moe.rukamori.archivetune.playback.MusicService
import moe.rukamori.archivetune.ui.island.DynamicIslandOverlayService
import moe.rukamori.archivetune.utils.dataStore

data class FloatingLyricsSnapshot(
    val enabled: Boolean = false,
    val userEnabled: Boolean = false,
    val systemOverlayPermitted: Boolean = false,
    val serviceOverlayMounted: Boolean = false,
    val islandOverlayMounted: Boolean = false,
    val islandMode: BitChordDynamicIslandMode = BitChordDynamicIslandMode.IN_APP,
    val islandSavedPosX: Int? = null,
    val islandSavedPosY: Int? = null,
    val showSetupPrompt: Boolean = false,
    val collapsedToOrb: Boolean = false,
    val hasTrack: Boolean = false,
    val songId: String = "",
    val title: String = "",
    val artist: String = "",
    val coverUrl: String = "",
    val vibrantColor: Int = 0,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val anchorPositionMs: Long = 0L,
    val anchorElapsedRealtimeMs: Long = 0L,
    val lyrics: List<LyricsEntry> = emptyList(),
    val isSynced: Boolean = false,
    val syncOffsetMs: Int = 0,
    val style: FloatingLyricsStyle = FloatingLyricsStyle.MOCHY_BUBBLE,
    val showInApp: Boolean = true,
    val touchLocked: Boolean = false,
    val fontScale: Float = 1f,
    val savedPosX: Int? = null,
    val savedPosY: Int? = null,
    val appInForeground: Boolean = false,
) {
    fun currentPositionMs(): Long {
        if (!isPlaying) return anchorPositionMs.coerceAtLeast(0L)
        val delta = (SystemClock.elapsedRealtime() - anchorElapsedRealtimeMs).coerceAtLeast(0L)
        val est = anchorPositionMs + (delta * playbackSpeed).toLong()
        return if (durationMs > 0L) est.coerceIn(0L, durationMs) else est.coerceAtLeast(0L)
    }
}

object FloatingLyricsController {
    private val _snapshot = MutableStateFlow(FloatingLyricsSnapshot())
    val snapshot: StateFlow<FloatingLyricsSnapshot> = _snapshot.asStateFlow()

    private val fallbackScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var attachedService: MusicService? = null
    private var collectorJob: Job? = null
    private var standalonePrefsJob: Job? = null
    private var playerListener: Player.Listener? = null

    @Volatile
    private var pendingEnableAfterPermission: Boolean = false

    @Volatile
    private var pendingIslandAfterPermission: Boolean = false

    fun markServiceOverlayMounted(mounted: Boolean) {
        _snapshot.update { it.copy(serviceOverlayMounted = mounted) }
    }

    fun markIslandOverlayMounted(mounted: Boolean) {
        _snapshot.update { it.copy(islandOverlayMounted = mounted) }
    }

    fun initializeFromContext(context: Context) {
        val appContext = context.applicationContext
        if (standalonePrefsJob?.isActive == true) return
        standalonePrefsJob = fallbackScope.launch {
            appContext.dataStore.data
                .map { prefs -> readPrefsBundle(prefs) }
                .distinctUntilChanged()
                .collectLatest { bundle ->
                    applyPrefsBundle(appContext, bundle)
                }
        }
    }

    private fun readPrefsBundle(prefs: Preferences): FloatingPrefsBundle =
        FloatingPrefsBundle(
            enabled = prefs[FloatingLyricsEnabledKey] ?: false,
            style = prefs[FloatingLyricsStyleKey]?.let { name ->
                FloatingLyricsStyle.entries.find { it.name == name }
            } ?: FloatingLyricsStyle.MOCHY_BUBBLE,
            showInApp = prefs[FloatingLyricsShowInAppKey] ?: true,
            collapsedToOrb = prefs[FloatingLyricsPillCollapsedKey] ?: false,
            touchLocked = prefs[FloatingLyricsTouchLockKey] ?: false,
            fontScale = (prefs[FloatingLyricsFontScaleKey] ?: 1f).coerceIn(0.75f, 1.45f),
            vibrantColor = prefs[LastVibrantColorKey] ?: 0,
            posX = prefs[FloatingLyricsPosXKey],
            posY = prefs[FloatingLyricsPosYKey],
            islandMode = prefs[BitChordDynamicIslandModeKey]?.let { name ->
                BitChordDynamicIslandMode.entries.find { it.name == name }
            } ?: BitChordDynamicIslandMode.IN_APP,
            islandPosX = prefs[DynamicIslandPosXKey],
            islandPosY = prefs[DynamicIslandPosYKey],
        )

    private fun applyPrefsBundle(appContext: Context, bundle: FloatingPrefsBundle) {
        val permitted = canDrawOverlays(appContext)
        val effectiveEnabled = bundle.enabled && permitted
        val effectiveIslandOverlay = bundle.islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE && permitted
        _snapshot.update { prev ->
            prev.copy(
                enabled = effectiveEnabled,
                userEnabled = bundle.enabled,
                systemOverlayPermitted = permitted,
                islandMode = bundle.islandMode,
                islandSavedPosX = bundle.islandPosX,
                islandSavedPosY = bundle.islandPosY,
                collapsedToOrb = bundle.collapsedToOrb,
                style = bundle.style,
                showInApp = bundle.showInApp,
                touchLocked = bundle.touchLocked,
                fontScale = bundle.fontScale,
                vibrantColor = if (bundle.vibrantColor != 0) bundle.vibrantColor else prev.vibrantColor,
                savedPosX = bundle.posX ?: prev.savedPosX,
                savedPosY = bundle.posY ?: prev.savedPosY,
            )
        }
        syncOverlayService(appContext, effectiveEnabled)
        syncDynamicIslandService(appContext, effectiveIslandOverlay)
    }

    fun canDrawOverlays(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }

    fun requestOverlayPermission(context: Context, forDynamicIsland: Boolean = false) {
        if (forDynamicIsland) {
            pendingIslandAfterPermission = true
        } else {
            pendingEnableAfterPermission = true
        }
        Toast.makeText(
            context,
            "Aktifkan izin 'Tampilkan di atas aplikasi lain' untuk Noctyra Music",
            Toast.LENGTH_LONG,
        ).show()
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            val fallback = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(fallback) }
        }
    }

    fun openAppDetailsSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun dismissSetupPrompt() {
        _snapshot.update { it.copy(showSetupPrompt = false) }
    }

    fun openSetupPrompt() {
        _snapshot.update { it.copy(showSetupPrompt = true) }
    }

    fun toggleCollapsedOrb(context: Context) {
        val next = !_snapshot.value.collapsedToOrb
        _snapshot.update { it.copy(collapsedToOrb = next) }
        val appContext = context.applicationContext
        fallbackScope.launch {
            appContext.dataStore.edit { prefs ->
                prefs[FloatingLyricsPillCollapsedKey] = next
            }
        }
    }

    fun setFloatingLyricsEnabled(context: Context, enable: Boolean) {
        val permitted = canDrawOverlays(context)
        val appContext = context.applicationContext
        if (enable && !permitted) {
            pendingEnableAfterPermission = true
            _snapshot.update {
                it.copy(
                    userEnabled = true,
                    systemOverlayPermitted = false,
                    enabled = false,
                    showSetupPrompt = true,
                )
            }
        } else {
            pendingEnableAfterPermission = false
            _snapshot.update {
                it.copy(
                    userEnabled = enable,
                    systemOverlayPermitted = permitted,
                    enabled = enable && permitted,
                    showSetupPrompt = false,
                )
            }
        }
        fallbackScope.launch {
            appContext.dataStore.edit { prefs ->
                prefs[FloatingLyricsEnabledKey] = enable
            }
            syncOverlayService(appContext, enable && permitted)
        }
    }

    fun setDynamicIslandMode(context: Context, mode: BitChordDynamicIslandMode) {
        val permitted = canDrawOverlays(context)
        val appContext = context.applicationContext
        if (mode == BitChordDynamicIslandMode.SYSTEM_WIDE && !permitted) {
            pendingIslandAfterPermission = true
            requestOverlayPermission(context, forDynamicIsland = true)
        } else if (mode != BitChordDynamicIslandMode.SYSTEM_WIDE) {
            pendingIslandAfterPermission = false
        }
        _snapshot.update {
            it.copy(
                islandMode = mode,
                systemOverlayPermitted = permitted,
            )
        }
        fallbackScope.launch {
            appContext.dataStore.edit { prefs ->
                prefs[BitChordDynamicIslandModeKey] = mode.name
            }
            syncDynamicIslandService(
                appContext,
                mode == BitChordDynamicIslandMode.SYSTEM_WIDE && permitted,
            )
        }
    }

    fun toggleFloatingLyrics(context: Context) {
        val currentlyUserEnabled = _snapshot.value.userEnabled || _snapshot.value.enabled
        setFloatingLyricsEnabled(context, !currentlyUserEnabled)
    }

    fun setTouchLocked(context: Context, locked: Boolean) {
        val appContext = context.applicationContext
        fallbackScope.launch {
            appContext.dataStore.edit { prefs ->
                prefs[FloatingLyricsTouchLockKey] = locked
            }
        }
    }

    fun saveOverlayPosition(context: Context, x: Int, y: Int) {
        _snapshot.update { it.copy(savedPosX = x, savedPosY = y) }
        val appContext = context.applicationContext
        fallbackScope.launch(Dispatchers.IO) {
            appContext.dataStore.edit { prefs ->
                prefs[FloatingLyricsPosXKey] = x
                prefs[FloatingLyricsPosYKey] = y
            }
        }
    }

    fun saveIslandOverlayPosition(context: Context, x: Int, y: Int) {
        _snapshot.update { it.copy(islandSavedPosX = x, islandSavedPosY = y) }
        val appContext = context.applicationContext
        fallbackScope.launch(Dispatchers.IO) {
            appContext.dataStore.edit { prefs ->
                prefs[DynamicIslandPosXKey] = x
                prefs[DynamicIslandPosYKey] = y
            }
        }
    }

    fun resetIslandOverlayPosition(context: Context) {
        _snapshot.update { it.copy(islandSavedPosX = null, islandSavedPosY = null) }
        val appContext = context.applicationContext
        fallbackScope.launch(Dispatchers.IO) {
            appContext.dataStore.edit { prefs ->
                prefs.remove(DynamicIslandPosXKey)
                prefs.remove(DynamicIslandPosYKey)
            }
        }
    }

    fun onAppForegroundChanged(context: Context, inForeground: Boolean) {
        val appContext = context.applicationContext
        val permitted = canDrawOverlays(appContext)
        val snapNow = _snapshot.value
        _snapshot.update {
            it.copy(
                appInForeground = inForeground,
                systemOverlayPermitted = permitted,
                enabled = it.userEnabled && permitted,
            )
        }
        if (snapNow.userEnabled && permitted) {
            syncOverlayService(appContext, true)
        }
        if (snapNow.islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE && permitted) {
            syncDynamicIslandService(appContext, true)
        }
    }

    fun onActivityResumed(context: Context) {
        val appContext = context.applicationContext
        val permitted = canDrawOverlays(appContext)
        _snapshot.update {
            it.copy(
                systemOverlayPermitted = permitted,
                enabled = it.userEnabled && permitted,
                showSetupPrompt = if (permitted) false else it.showSetupPrompt,
            )
        }
        if ((pendingEnableAfterPermission || _snapshot.value.userEnabled) && permitted) {
            pendingEnableAfterPermission = false
            syncOverlayService(appContext, true)
        } else if (!permitted) {
            syncOverlayService(appContext, false)
        }

        val wantIslandSystemWide = pendingIslandAfterPermission ||
            _snapshot.value.islandMode == BitChordDynamicIslandMode.SYSTEM_WIDE
        if (wantIslandSystemWide && permitted) {
            pendingIslandAfterPermission = false
            syncDynamicIslandService(appContext, true)
        } else if (!permitted) {
            syncDynamicIslandService(appContext, false)
        }
    }

    fun syncOverlayService(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        if (enabled && canDrawOverlays(appContext)) {
            runCatching {
                appContext.startService(Intent(appContext, FloatingLyricsService::class.java))
            }
        } else {
            runCatching {
                appContext.stopService(Intent(appContext, FloatingLyricsService::class.java))
            }
        }
    }

    fun syncDynamicIslandService(context: Context, enabled: Boolean) {
        val appContext = context.applicationContext
        if (enabled && canDrawOverlays(appContext)) {
            runCatching {
                appContext.startService(Intent(appContext, DynamicIslandOverlayService::class.java))
            }
        } else {
            runCatching {
                appContext.stopService(Intent(appContext, DynamicIslandOverlayService::class.java))
            }
        }
    }

    // Transport actions invoked by Dynamic Island & Floating Lyrics overlays (In-App & Outside App!)
    fun togglePlayPause() {
        val player = attachedService?.player ?: return
        fallbackScope.launch(Dispatchers.Main.immediate) {
            if (player.isPlaying) {
                player.pause()
            } else {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0L)
                }
                player.play()
            }
            syncPlayerAnchor(player)
        }
    }

    fun skipNext() {
        val player = attachedService?.player ?: return
        fallbackScope.launch(Dispatchers.Main.immediate) {
            if (player.hasNextMediaItem()) {
                player.seekToNextMediaItem()
            } else {
                player.seekToNext()
            }
            if (!player.playWhenReady) {
                player.play()
            }
            syncPlayerAnchor(player)
        }
    }

    fun skipPrevious() {
        val player = attachedService?.player ?: return
        fallbackScope.launch(Dispatchers.Main.immediate) {
            if (player.currentPosition > 3_500L || !player.hasPreviousMediaItem()) {
                player.seekTo(0L)
            } else {
                player.seekToPreviousMediaItem()
            }
            if (!player.playWhenReady) {
                player.play()
            }
            syncPlayerAnchor(player)
        }
    }

    fun seekToFraction(fraction: Float) {
        val player = attachedService?.player ?: return
        fallbackScope.launch(Dispatchers.Main.immediate) {
            val dur = player.duration.takeIf { it > 0L } ?: _snapshot.value.durationMs.takeIf { it > 0L } ?: return@launch
            val targetMs = (dur * fraction.coerceIn(0f, 1f)).toLong()
            player.seekTo(targetMs)
            syncPlayerAnchor(player)
        }
    }

    fun openMainApp(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Live zero-latency bridge from `LyricsDelegate` so parsed TTML/LRC/word-synced/translated
     * lyrics inside the app push straight into both Dynamic Island & Mochy Floating Pill without re-fetching.
     */
    fun onInAppLyricsUpdated(
        songId: String,
        entries: List<LyricsEntry>,
        isSynced: Boolean,
        syncOffsetMs: Int = 0,
    ) {
        if (songId.isBlank() || entries.isEmpty()) return
        _snapshot.update { prev ->
            if (prev.songId.isNotBlank() && prev.songId != songId) {
                prev
            } else {
                prev.copy(
                    lyrics = entries,
                    isSynced = isSynced,
                    syncOffsetMs = syncOffsetMs,
                )
            }
        }
    }

    internal fun parseAnyLyricsFormat(rawLyrics: String?, durationMs: Long): Pair<List<LyricsEntry>, Boolean> {
        val raw = rawLyrics?.trim().orEmpty()
        if (raw.isBlank() || raw == LyricsEntity.LYRICS_NOT_FOUND) return emptyList<LyricsEntry>() to false

        if (LrcParser.isTtml(raw)) {
            val ttmlEntries = runCatching { LrcParser.parseTtml(raw) }.getOrDefault(emptyList())
            if (ttmlEntries.isNotEmpty()) {
                return ttmlEntries to true
            }
        }

        if (LrcParser.isLineSyncedLrc(raw)) {
            val lrcEntries = runCatching { LrcParser.parseLyrics(raw) }.getOrDefault(emptyList())
            if (lrcEntries.isNotEmpty()) {
                return lrcEntries to true
            }
        }

        val fallbackLrc = runCatching { LrcParser.parseLyrics(raw) }.getOrDefault(emptyList())
        if (fallbackLrc.isNotEmpty()) {
            return fallbackLrc to fallbackLrc.any { it.time > 0L }
        }

        val plainLines = raw
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("[") }
            .toList()
        if (plainLines.isEmpty()) return emptyList<LyricsEntry>() to false
        val safeDur = durationMs.takeIf { it > 8_000L } ?: (plainLines.size * 3_500L)
        val step = (safeDur / plainLines.size.coerceAtLeast(1)).coerceAtLeast(1_800L)
        val paced = plainLines.mapIndexed { idx, line ->
            LyricsEntry(time = idx * step, text = line)
        }
        return paced to true
    }

    private fun syncPlayerAnchor(player: Player) {
        val currentItem = player.currentMediaItem
        val isPlayingNow = player.playWhenReady &&
            player.playbackState != Player.STATE_ENDED &&
            player.playbackState != Player.STATE_IDLE
        val pos = player.currentPosition.coerceAtLeast(0L)
        val rawDur = player.duration
        val speed = player.playbackParameters.speed.coerceAtLeast(0.25f)
        _snapshot.update { prev ->
            val newItemId = currentItem?.mediaId.orEmpty()
            val switchedTrack = newItemId.isNotBlank() && prev.songId.isNotBlank() && newItemId != prev.songId
            val metaTitle = currentItem?.mediaMetadata?.title?.toString().orEmpty()
            val metaArtist = currentItem?.mediaMetadata?.artist?.toString().orEmpty()
            val metaArt = currentItem?.mediaMetadata?.artworkUri?.toString().orEmpty()
            prev.copy(
                hasTrack = currentItem != null,
                songId = if (newItemId.isNotBlank()) newItemId else prev.songId,
                title = if (switchedTrack && metaTitle.isNotBlank()) metaTitle else prev.title,
                artist = if (switchedTrack && metaArtist.isNotBlank()) metaArtist else prev.artist,
                coverUrl = if (switchedTrack && metaArt.isNotBlank()) metaArt else prev.coverUrl,
                lyrics = if (switchedTrack) emptyList() else prev.lyrics,
                isSynced = if (switchedTrack) false else prev.isSynced,
                isPlaying = isPlayingNow,
                durationMs = if (rawDur > 0L) rawDur else if (switchedTrack) 0L else prev.durationMs,
                playbackSpeed = speed,
                anchorPositionMs = if (switchedTrack) 0L else pos,
                anchorElapsedRealtimeMs = SystemClock.elapsedRealtime(),
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun attachMusicService(
        service: MusicService,
        scope: CoroutineScope,
        database: MusicDatabase,
        dataStore: DataStore<Preferences>,
        lyricsHelper: LyricsHelper,
    ) {
        detachMusicService(service)
        attachedService = service

        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) = syncPlayerAnchor(service.player)
            override fun onPlaybackStateChanged(playbackState: Int) = syncPlayerAnchor(service.player)
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) = syncPlayerAnchor(service.player)
            override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) = syncPlayerAnchor(service.player)
            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int,
            ) = syncPlayerAnchor(service.player)
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = syncPlayerAnchor(service.player)
        }
        playerListener = listener
        fallbackScope.launch(Dispatchers.Main.immediate) {
            service.player.addListener(listener)
            syncPlayerAnchor(service.player)
        }

        collectorJob = scope.launch {
            // 1. Preferences collector (drives both FloatingLyricsService and DynamicIslandOverlayService!)
            launch {
                dataStore.data
                    .map { prefs -> readPrefsBundle(prefs) }
                    .distinctUntilChanged()
                    .collectLatest { bundle ->
                        applyPrefsBundle(service, bundle)
                    }
            }

            // 2. Track metadata + reactive database (TTML + LRC + plain + sync offset) + network lyrics collector
            launch {
                service.currentMediaMetadata
                    .flatMapLatest { meta ->
                        if (meta == null) {
                            flowOf(Triple(null, null, 0))
                        } else {
                            database.lyrics(meta.id).distinctUntilChanged().map { entity ->
                                val offsetMs = if (_snapshot.value.songId == meta.id) _snapshot.value.syncOffsetMs else 0
                                Triple(meta, entity, offsetMs)
                            }
                        }
                    }
                    .collectLatest { (meta, lyricsEntity, offsetMs) ->
                        if (meta == null) {
                            _snapshot.update {
                                it.copy(
                                    hasTrack = false,
                                    songId = "",
                                    title = "",
                                    artist = "",
                                    coverUrl = "",
                                    lyrics = emptyList(),
                                    isSynced = false,
                                    syncOffsetMs = 0,
                                )
                            }
                            return@collectLatest
                        }

                        val artistText = meta.artists.joinToString(", ") { it.name }
                        val durationMs = if (meta.duration > 0) {
                            meta.duration * 1000L
                        } else {
                            withContext(Dispatchers.Main.immediate) { service.player.duration.coerceAtLeast(0L) }
                        }

                        _snapshot.update { prev ->
                            val sameSong = prev.songId == meta.id
                            prev.copy(
                                hasTrack = true,
                                songId = meta.id,
                                title = meta.title,
                                artist = artistText,
                                coverUrl = meta.thumbnailUrl.orEmpty(),
                                durationMs = if (durationMs > 0L) durationMs else prev.durationMs,
                                syncOffsetMs = offsetMs,
                                lyrics = if (sameSong) prev.lyrics else emptyList(),
                                isSynced = if (sameSong) prev.isSynced else false,
                            )
                        }

                        var rawLyrics = lyricsEntity?.lyrics?.takeUnless { it == LyricsEntity.LYRICS_NOT_FOUND }

                        if (rawLyrics.isNullOrBlank()) {
                            rawLyrics = withContext(Dispatchers.IO) {
                                withTimeoutOrNull(18_000L) {
                                    runCatching { lyricsHelper.getLyrics(meta) }.getOrNull()
                                }?.takeUnless { it.isBlank() || it == LyricsEntity.LYRICS_NOT_FOUND }
                            }
                            if (!rawLyrics.isNullOrBlank()) {
                                val fetched = rawLyrics
                                runCatching {
                                    database.query {
                                        upsert(LyricsEntity(id = meta.id, lyrics = fetched))
                                    }
                                }
                            }
                        }

                        val (parsedEntries, synced) = withContext(Dispatchers.Default) {
                            parseAnyLyricsFormat(rawLyrics, durationMs)
                        }

                        withContext(Dispatchers.Main.immediate) {
                            syncPlayerAnchor(service.player)
                        }
                        _snapshot.update { prev ->
                            val finalEntries = if (parsedEntries.isNotEmpty()) {
                                parsedEntries
                            } else if (prev.songId == meta.id && prev.lyrics.isNotEmpty()) {
                                prev.lyrics
                            } else {
                                emptyList()
                            }
                            val finalSynced = if (parsedEntries.isNotEmpty()) synced else prev.isSynced
                            prev.copy(
                                hasTrack = true,
                                songId = meta.id,
                                title = meta.title,
                                artist = artistText,
                                coverUrl = meta.thumbnailUrl.orEmpty(),
                                durationMs = if (durationMs > 0L) durationMs else prev.durationMs,
                                syncOffsetMs = offsetMs,
                                lyrics = finalEntries,
                                isSynced = finalSynced && finalEntries.isNotEmpty(),
                            )
                        }
                    }
            }
        }
    }

    fun detachMusicService(service: MusicService) {
        if (attachedService !== service && attachedService != null) return
        collectorJob?.cancel()
        collectorJob = null
        playerListener?.let { listener ->
            runCatching { service.player.removeListener(listener) }
        }
        playerListener = null
        if (attachedService === service) {
            attachedService = null
        }
    }
}

private data class FloatingPrefsBundle(
    val enabled: Boolean,
    val style: FloatingLyricsStyle,
    val showInApp: Boolean,
    val collapsedToOrb: Boolean,
    val touchLocked: Boolean,
    val fontScale: Float,
    val vibrantColor: Int,
    val posX: Int?,
    val posY: Int?,
    val islandMode: BitChordDynamicIslandMode,
    val islandPosX: Int?,
    val islandPosY: Int?,
)

/**
 * Mochy `PillLook.kt` WCAG 4.5:1 contrast solver: preserves cover accent hue while guaranteeing crisp ink readability.
 */
internal fun resolveFloatingBubbleColors(vibrantArgb: Int): Pair<Color, Color> {
    val darkInk = 0xFF0D0D0E.toInt()
    val lightInk = android.graphics.Color.WHITE
    if (vibrantArgb == 0) return Color(0xFFE8EEF1) to Color(0xFF0D0D0E)

    var fill = vibrantArgb or (0xFF shl 24)
    val preferDarkInk = ColorUtils.calculateContrast(darkInk, fill) >= ColorUtils.calculateContrast(lightInk, fill)
    val inkArgb = if (preferDarkInk) darkInk else lightInk
    val away = if (preferDarkInk) android.graphics.Color.WHITE else android.graphics.Color.BLACK
    var steps = 0
    while (ColorUtils.calculateContrast(inkArgb, fill) < 4.5 && steps < 12) {
        fill = ColorUtils.blendARGB(fill, away, 0.10f)
        steps++
    }
    return Color(fill) to Color(inkArgb)
}
