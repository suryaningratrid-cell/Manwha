/*
 * Noctyra Music (2026)
 * Music Video Playback Engine & Surface
 * Ported natively from BitChord MusicVideoPlayer.kt (https://github.com/kushagrasinghx/BitChord, GPL-3.0).
 *
 * Runs a silent secondary Media3 ExoPlayer locked to MusicService's primary audio clock:
 * audio, EQ, Spatial Flow, Crossfade, cache, and background playback remain 100% uninterrupted
 * when switching seamlessly between Song (Audio) and Video modes!
 */

package moe.rukamori.archivetune.ui.player.video

import android.content.Context
import android.view.TextureView
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.rukamori.archivetune.innertube.SearchFilter
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.innertube.models.SongItem
import moe.rukamori.archivetune.innertube.models.YouTubeClient
import moe.rukamori.archivetune.innertube.models.response.PlayerResponse
import moe.rukamori.archivetune.utils.PlaybackDataResolver
import moe.rukamori.archivetune.utils.resolver.PlaybackStreamUrlDecipher
import timber.log.Timber
import kotlin.math.abs

data class ResolvedMusicVideoStream(
    val sourceTrackId: String,
    val resolvedVideoId: String,
    val url: String,
    val userAgent: String,
    val width: Int,
    val height: Int,
    val expiresAtMs: Long,
)

enum class MusicVideoUiStatus {
    IDLE,
    LOADING,
    READY,
    UNAVAILABLE,
}

@OptIn(UnstableApi::class)
object MusicVideoEngine {
    private const val TAG = "NoctyraMusicVideo"
    private const val SYNC_INTERVAL_MS = 250L
    private const val IGNORE_DRIFT_MS = 35L
    private const val SEEK_DRIFT_MS = 450L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var primaryPlayer: Player? = null
    private var videoPlayer: ExoPlayer? = null
    private var activeSurface: TextureView? = null
    private var loadJob: Job? = null
    private var syncJob: Job? = null

    private var requestedTrackId: String? = null
    private var requestedTitle: String? = null
    private var requestedArtist: String? = null
    private var maxHeightCap: Int = 720
    private var videoWanted: Boolean = false

    private val streamCache = LinkedHashMap<String, ResolvedMusicVideoStream>()
    private val unavailableTracks = HashSet<String>()

    private val _status = MutableStateFlow(MusicVideoUiStatus.IDLE)
    val status: StateFlow<MusicVideoUiStatus> = _status.asStateFlow()

    private val _activeResolution = MutableStateFlow<Int?>(null)
    val activeResolution: StateFlow<Int?> = _activeResolution.asStateFlow()

    private val _aspectRatio = MutableStateFlow(16f / 9f)
    val aspectRatio: StateFlow<Float> = _aspectRatio.asStateFlow()

    private val primaryListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncNow()
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            syncNow()
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int,
        ) {
            syncNow(forceSeek = true)
        }
    }

    private val videoListener = object : Player.Listener {
        override fun onRenderedFirstFrame() {
            _status.value = MusicVideoUiStatus.READY
            syncNow()
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && videoSize.height > 0) {
                val w = videoSize.width * videoSize.pixelWidthHeightRatio
                _aspectRatio.value = (w / videoSize.height.toFloat()).coerceIn(0.5f, 2.5f)
                _activeResolution.value = videoSize.height
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val trackId = requestedTrackId
            Timber.tag(TAG).w(error, "MusicVideo playback error for %s", trackId)
            if (trackId != null) {
                streamCache.remove("$trackId:$maxHeightCap")
                unavailableTracks.add(trackId)
            }
            _status.value = MusicVideoUiStatus.UNAVAILABLE
            stopSyncLoop()
        }
    }

    fun bindState(
        context: Context,
        primary: Player?,
        enabled: Boolean,
        trackId: String?,
        title: String?,
        artist: String?,
        maxHeight: Int = 720,
    ) {
        if (this.primaryPlayer !== primary) {
            this.primaryPlayer?.removeListener(primaryListener)
            this.primaryPlayer = primary
            primary?.addListener(primaryListener)
        }

        val cleanTrackId = trackId?.trim()?.takeIf { it.isNotBlank() }
        val changed =
            videoWanted != enabled ||
                requestedTrackId != cleanTrackId ||
                maxHeightCap != maxHeight

        videoWanted = enabled
        requestedTrackId = cleanTrackId
        requestedTitle = title
        requestedArtist = artist
        maxHeightCap = maxHeight.coerceIn(360, 1080)

        if (!enabled || cleanTrackId == null || activeSurface == null) {
            if (!enabled || cleanTrackId == null) {
                unload()
            }
            return
        }

        if (changed || (_status.value == MusicVideoUiStatus.IDLE && activeSurface != null)) {
            loadForCurrentTrack(context.applicationContext)
        }
    }

    fun attachSurface(context: Context, view: TextureView) {
        activeSurface = view
        val exo = ensureVideoPlayer(context.applicationContext, userAgent = null)
        exo.setVideoTextureView(view)
        if (videoWanted && requestedTrackId != null) {
            loadForCurrentTrack(context.applicationContext)
        }
    }

    fun detachSurface(view: TextureView) {
        if (activeSurface === view) {
            videoPlayer?.clearVideoTextureView(view)
            activeSurface = null
            stopSyncLoop()
            videoPlayer?.pause()
        }
    }

    private fun ensureVideoPlayer(appContext: Context, userAgent: String?): ExoPlayer {
        val existing = videoPlayer
        if (existing != null && userAgent == null) return existing
        if (existing != null && userAgent != null) {
            // Rebuild MediaSourceFactory per stream below without tearing down decoder unnecessarily
            return existing
        }
        return ExoPlayer.Builder(appContext)
            .build()
            .apply {
                volume = 0f
                repeatMode = Player.REPEAT_MODE_OFF
                trackSelectionParameters = trackSelectionParameters
                    .buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                    .build()
                addListener(videoListener)
            }
            .also { videoPlayer = it }
    }

    private fun loadForCurrentTrack(appContext: Context) {
        val trackId = requestedTrackId ?: return
        if (trackId in unavailableTracks) {
            _status.value = MusicVideoUiStatus.UNAVAILABLE
            return
        }

        loadJob?.cancel()
        _status.value = MusicVideoUiStatus.LOADING

        val cacheKey = "$trackId:$maxHeightCap"
        val cached = streamCache[cacheKey]?.takeIf { it.expiresAtMs > System.currentTimeMillis() }
        if (cached != null) {
            prepareStreamOnMain(appContext, cached)
            return
        }

        val titleSnapshot = requestedTitle.orEmpty()
        val artistSnapshot = requestedArtist.orEmpty()
        val durationSecHint = ((primaryPlayer?.duration ?: 0L) / 1000L).toInt()

        loadJob = scope.launch {
            val resolved = withContext(Dispatchers.IO) {
                resolveMusicVideoStream(
                    trackId = trackId,
                    title = titleSnapshot,
                    artist = artistSnapshot,
                    durationSecHint = durationSecHint,
                    maxHeight = maxHeightCap,
                )
            }
            if (requestedTrackId != trackId || !videoWanted) return@launch
            if (resolved == null) {
                unavailableTracks.add(trackId)
                _status.value = MusicVideoUiStatus.UNAVAILABLE
                return@launch
            }
            streamCache[cacheKey] = resolved
            prepareStreamOnMain(appContext, resolved)
        }
    }

    private fun prepareStreamOnMain(appContext: Context, stream: ResolvedMusicVideoStream) {
        val exo = ensureVideoPlayer(appContext, stream.userAgent)
        activeSurface?.let { exo.setVideoTextureView(it) }

        val dataSourceFactory = OkHttpDataSource.Factory(PlaybackDataResolver.currentStreamClient())
            .setUserAgent(stream.userAgent)
        val mediaSource = DefaultMediaSourceFactory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(stream.url))

        val startPos = (primaryPlayer?.currentPosition ?: 0L).coerceAtLeast(0L)
        exo.setMediaSource(mediaSource, startPos)
        exo.prepare()
        exo.playWhenReady = primaryPlayer?.isPlaying == true
        startSyncLoop()
    }

    private fun startSyncLoop() {
        syncJob?.cancel()
        syncJob = scope.launch {
            while (isActive && videoWanted && activeSurface != null) {
                syncNow()
                delay(SYNC_INTERVAL_MS)
            }
        }
    }

    private fun stopSyncLoop() {
        syncJob?.cancel()
        syncJob = null
    }

    private fun syncNow(forceSeek: Boolean = false) {
        val main = primaryPlayer ?: return
        val vid = videoPlayer ?: return
        if (vid.playbackState == Player.STATE_IDLE) return

        val shouldPlay = main.isPlaying && videoWanted && activeSurface != null
        if (vid.playWhenReady != shouldPlay) {
            vid.playWhenReady = shouldPlay
        }
        if (!shouldPlay) return

        val mainPos = main.currentPosition.coerceAtLeast(0L)
        val vidDur = vid.duration
        if (vidDur > 0L && mainPos >= vidDur) {
            vid.pause()
            return
        }

        val drift = mainPos - vid.currentPosition
        val baseSpeed = main.playbackParameters.speed.coerceIn(0.5f, 2f)

        when {
            forceSeek || abs(drift) >= SEEK_DRIFT_MS -> {
                vid.seekTo((mainPos + 120L).coerceAtLeast(0L))
                if (vid.playbackParameters.speed != baseSpeed) {
                    vid.playbackParameters = PlaybackParameters(baseSpeed)
                }
            }
            abs(drift) <= IGNORE_DRIFT_MS -> {
                if (vid.playbackParameters.speed != baseSpeed) {
                    vid.playbackParameters = PlaybackParameters(baseSpeed)
                }
            }
            else -> {
                // BitChord smooth rate nudge (±3%) so video glides onto audio clock without a visible frame jump
                val nudge = (drift / 4500f).coerceIn(-0.03f, 0.03f)
                val targetSpeed = (baseSpeed * (1f + nudge)).coerceIn(0.5f, 2f)
                if (abs(vid.playbackParameters.speed - targetSpeed) > 0.004f) {
                    vid.playbackParameters = PlaybackParameters(targetSpeed)
                }
            }
        }
    }

    fun unload() {
        loadJob?.cancel()
        stopSyncLoop()
        videoPlayer?.stop()
        videoPlayer?.clearMediaItems()
        _status.value = MusicVideoUiStatus.IDLE
        _activeResolution.value = null
    }

    private suspend fun resolveMusicVideoStream(
        trackId: String,
        title: String,
        artist: String,
        durationSecHint: Int,
        maxHeight: Int,
    ): ResolvedMusicVideoStream? {
        // 1. Try direct videoId first (works for OMV/UGC music videos)
        val direct = fetchBestVideoFormatForId(trackId, maxHeight, requireNonSquare = true)
        if (direct != null) return direct.copy(sourceTrackId = trackId)

        // 2. If the current track is an ATV (square static art), search official music video matching title + artist
        if (title.isNotBlank()) {
            val query = "$title $artist official video".trim()
            val candidateId = runCatching {
                val searchRes = YouTube.search(query, SearchFilter.FILTER_VIDEO).getOrNull()
                searchRes?.items
                    ?.filterIsInstance<SongItem>()
                    ?.firstOrNull { item ->
                        item.id != trackId &&
                            (durationSecHint <= 0 || item.duration == null || abs(item.duration!! - durationSecHint) <= 25)
                    }
                    ?.id
            }.getOrNull()

            if (candidateId != null) {
                val matched = fetchBestVideoFormatForId(candidateId, maxHeight, requireNonSquare = false)
                if (matched != null) {
                    return matched.copy(sourceTrackId = trackId)
                }
            }
        }
        return null
    }

    private suspend fun fetchBestVideoFormatForId(
        videoId: String,
        maxHeight: Int,
        requireNonSquare: Boolean,
    ): ResolvedMusicVideoStream? {
        val authState = YouTube.currentPlaybackAuthState()
        val signatureTs = PlaybackStreamUrlDecipher.getSignatureTimestampOrNull(videoId)
        val clients = listOf(
            YouTubeClient.ANDROID_VR_NO_AUTH,
            YouTubeClient.ANDROID_VR_1_61_48,
            YouTubeClient.IOS,
            YouTubeClient.WEB,
        )

        for (client in clients) {
            val response = runCatching {
                YouTube.player(
                    videoId = videoId,
                    playlistId = null,
                    client = client,
                    signatureTimestamp = signatureTs,
                    setLogin = client.loginSupported && authState.hasPlaybackLoginContext,
                    authState = authState,
                ).getOrNull()
            }.getOrNull() ?: continue

            val isAtv = response.videoDetails?.musicVideoType == "MUSIC_VIDEO_TYPE_ATV"
            if (requireNonSquare && isAtv) return null

            val allVideoFormats: List<PlayerResponse.StreamingData.Format> = buildList {
                response.streamingData?.adaptiveFormats?.let(::addAll)
                response.streamingData?.formats?.let(::addAll)
            }.filter { fmt ->
                !fmt.isAudio &&
                    (fmt.width ?: 0) > 0 &&
                    (fmt.height ?: 0) > 0 &&
                    (!requireNonSquare || fmt.width != fmt.height) &&
                    (fmt.mimeType.startsWith("video/mp4") || fmt.mimeType.startsWith("video/webm"))
            }

            if (allVideoFormats.isEmpty()) continue

            // Prefer H.264/MP4 within maxHeight cap for universal hardware decode, then WebM/VP9
            val sorted = allVideoFormats.sortedWith(
                compareByDescending<PlayerResponse.StreamingData.Format> { (it.height ?: 0) <= maxHeight }
                    .thenByDescending { it.mimeType.contains("avc1") || it.mimeType.startsWith("video/mp4") }
                    .thenByDescending { (it.height ?: 0).coerceAtMost(maxHeight) }
                    .thenByDescending { it.bitrate },
            )

            for (candidate in sorted.take(4)) {
                val url = PlaybackStreamUrlDecipher.findUrlOrNull(
                    format = candidate,
                    videoId = videoId,
                    client = client,
                    authState = authState,
                ) ?: continue

                val expiresSec = response.streamingData?.expiresInSeconds ?: 18_000
                return ResolvedMusicVideoStream(
                    sourceTrackId = videoId,
                    resolvedVideoId = videoId,
                    url = url,
                    userAgent = client.userAgent,
                    width = candidate.width ?: 1280,
                    height = candidate.height ?: 720,
                    expiresAtMs = System.currentTimeMillis() + (expiresSec * 1000L) - 60_000L,
                )
            }
        }
        return null
    }
}

@Composable
fun MusicVideoSurface(
    primaryPlayer: Player?,
    enabled: Boolean,
    trackId: String?,
    title: String?,
    artist: String?,
    maxHeight: Int = 720,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val status by MusicVideoEngine.status.collectAsState()
    val activeResolution by MusicVideoEngine.activeResolution.collectAsState()

    LaunchedEffect(primaryPlayer, enabled, trackId, title, artist, maxHeight) {
        MusicVideoEngine.bindState(
            context = context,
            primary = primaryPlayer,
            enabled = enabled,
            trackId = trackId,
            title = title,
            artist = artist,
            maxHeight = maxHeight,
        )
    }

    if (!enabled) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    isOpaque = false
                    MusicVideoEngine.attachSurface(ctx, this)
                }
            },
            modifier = Modifier.fillMaxSize(),
            onRelease = { view ->
                MusicVideoEngine.detachSurface(view)
            },
        )

        DisposableEffect(Unit) {
            onDispose {
                // Ensure clean pause if composable leaves hierarchy
            }
        }

        AnimatedVisibility(
            visible = status == MusicVideoUiStatus.LOADING,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            CircularProgressIndicator(
                color = Color.White.copy(alpha = 0.85f),
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(32.dp),
            )
        }

        if (status == MusicVideoUiStatus.UNAVAILABLE) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "No Music Video found for this track",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        if (status == MusicVideoUiStatus.READY && activeResolution != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.52f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "${activeResolution}p",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
