/*
 * Noctyra Music (2026)
 * Music Video Playback Engine & Surface
 * Ported & unified from BitChord (kushagrasinghx/BitChord), SimpMusic (maxrave-dev/SimpMusic),
 * and Mochy-Music YouTubeVideoLookup (realidkroo/Mochy-Music) — GPL-3.0.
 */

package moe.rukamori.archivetune.ui.player.video

import android.content.Context
import android.graphics.Matrix
import android.view.TextureView
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import moe.rukamori.archivetune.innertube.models.WatchEndpoint.WatchEndpointMusicSupportedConfigs.WatchEndpointMusicConfig.Companion.MUSIC_VIDEO_TYPE_ATV
import moe.rukamori.archivetune.innertube.models.WatchEndpoint.WatchEndpointMusicSupportedConfigs.WatchEndpointMusicConfig.Companion.MUSIC_VIDEO_TYPE_OMV
import moe.rukamori.archivetune.innertube.models.WatchEndpoint.WatchEndpointMusicSupportedConfigs.WatchEndpointMusicConfig.Companion.MUSIC_VIDEO_TYPE_UGC
import moe.rukamori.archivetune.innertube.models.YouTubeClient
import moe.rukamori.archivetune.innertube.models.response.PlayerResponse
import moe.rukamori.archivetune.playback.engine.PlayerEngineHolder
import moe.rukamori.archivetune.utils.PlaybackDataResolver
import moe.rukamori.archivetune.utils.resolver.PlaybackStreamUrlDecipher
import timber.log.Timber
import java.util.Locale
import kotlin.math.abs

data class ResolvedMusicVideoStream(
    val sourceTrackId: String,
    val resolvedVideoId: String,
    val url: String,
    val userAgent: String,
    val width: Int,
    val height: Int,
    val hasMuxedAudio: Boolean,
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
    private const val IGNORE_DRIFT_MS = 45L
    private const val SEEK_DRIFT_MS = 500L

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
    private var cropToFill: Boolean = true

    private var currentVideoWidth: Int = 1280
    private var currentVideoHeight: Int = 720

    private val streamCache = LinkedHashMap<String, ResolvedMusicVideoStream>()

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
            activeSurface?.let(::applySurfaceTransform)
            syncNow()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY && _status.value == MusicVideoUiStatus.LOADING) {
                activeSurface?.let(::applySurfaceTransform)
            }
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && videoSize.height > 0) {
                currentVideoWidth = (videoSize.width * videoSize.pixelWidthHeightRatio).toInt().coerceAtLeast(1)
                currentVideoHeight = videoSize.height.coerceAtLeast(1)
                _aspectRatio.value = (currentVideoWidth.toFloat() / currentVideoHeight.toFloat()).coerceIn(0.5f, 2.5f)
                _activeResolution.value = videoSize.height
                activeSurface?.let(::applySurfaceTransform)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val trackId = requestedTrackId
            Timber.tag(TAG).w(error, "MusicVideo playback error for %s", trackId)
            if (trackId != null) {
                streamCache.remove("$trackId:$maxHeightCap")
            }
            _status.value = MusicVideoUiStatus.UNAVAILABLE
            stopSyncLoop()
        }
    }

    fun setCropMode(crop: Boolean) {
        cropToFill = crop
        activeSurface?.let(::applySurfaceTransform)
    }

    private fun applySurfaceTransform(view: TextureView) {
        val viewW = view.width.toFloat()
        val viewH = view.height.toFloat()
        if (viewW <= 0f || viewH <= 0f || currentVideoWidth <= 0 || currentVideoHeight <= 0) return

        val videoRatio = currentVideoWidth.toFloat() / currentVideoHeight.toFloat()
        val viewRatio = viewW / viewH

        val scaleX: Float
        val scaleY: Float
        if (cropToFill) {
            if (videoRatio > viewRatio) {
                scaleX = videoRatio / viewRatio
                scaleY = 1f
            } else {
                scaleX = 1f
                scaleY = viewRatio / videoRatio
            }
        } else {
            if (videoRatio > viewRatio) {
                scaleX = 1f
                scaleY = viewRatio / videoRatio
            } else {
                scaleX = videoRatio / viewRatio
                scaleY = 1f
            }
        }

        val matrix = Matrix()
        matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
        view.setTransform(matrix)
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

        if (!enabled || cleanTrackId == null) {
            unload()
            return
        }

        if (activeSurface != null && (changed || _status.value == MusicVideoUiStatus.IDLE)) {
            loadForCurrentTrack(context.applicationContext)
        }
    }

    fun retry(context: Context) {
        val trackId = requestedTrackId ?: return
        streamCache.remove("$trackId:$maxHeightCap")
        loadForCurrentTrack(context.applicationContext)
    }

    fun attachSurface(context: Context, view: TextureView) {
        activeSurface = view
        view.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            (v as? TextureView)?.let(::applySurfaceTransform)
        }
        val exo = ensureVideoPlayer(context.applicationContext)
        exo.setVideoTextureView(view)
        applySurfaceTransform(view)
        if (videoWanted && requestedTrackId != null) {
            if (_status.value != MusicVideoUiStatus.READY || exo.playbackState == Player.STATE_IDLE) {
                loadForCurrentTrack(context.applicationContext)
            } else {
                syncNow()
            }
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

    private fun ensureVideoPlayer(appContext: Context): ExoPlayer {
        videoPlayer?.let { return it }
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
                _status.value = MusicVideoUiStatus.UNAVAILABLE
                return@launch
            }
            streamCache[cacheKey] = resolved
            prepareStreamOnMain(appContext, resolved)
        }
    }

    private val sharedVideoHttpClient by lazy { PlayerEngineHolder().mediaOkHttpClient }

    private fun prepareStreamOnMain(appContext: Context, stream: ResolvedMusicVideoStream) {
        val exo = ensureVideoPlayer(appContext)
        currentVideoWidth = stream.width.coerceAtLeast(1)
        currentVideoHeight = stream.height.coerceAtLeast(1)
        activeSurface?.let {
            exo.setVideoTextureView(it)
            applySurfaceTransform(it)
        }

        // Use PlayerEngineHolder().mediaOkHttpClient so StreamClientUtils applies exact Origin/Referer/User-Agent per client URL!
        val dataSourceFactory = OkHttpDataSource.Factory(sharedVideoHttpClient)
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
                vid.seekTo((mainPos + 90L).coerceAtLeast(0L))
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

    private fun cleanSearchToken(raw: String): String =
        raw.replace(Regex("\\((?:feat\\.?|ft\\.?|audio|lyric[s]?|official audio)[^)]*\\)", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("\\[(?:audio|lyric[s]?|visualizer)[^\\]]*\\]", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private suspend fun isAlreadyMusicVideo(trackId: String, authState: moe.rukamori.archivetune.innertube.PlaybackAuthState): Boolean {
        val meta = runCatching {
            YouTube.player(
                videoId = trackId,
                playlistId = null,
                client = YouTubeClient.WEB_REMIX,
                setLogin = authState.hasPlaybackLoginContext,
                authState = authState,
            ).getOrNull()
        }.getOrNull() ?: return false
        val mvType = meta.videoDetails?.musicVideoType
        if (mvType == MUSIC_VIDEO_TYPE_ATV) return false
        if (mvType == MUSIC_VIDEO_TYPE_OMV || mvType == MUSIC_VIDEO_TYPE_UGC) return true
        val author = meta.videoDetails?.author.orEmpty()
        return !author.endsWith(" - Topic", ignoreCase = true) && mvType != null
    }

    private suspend fun resolveMusicVideoStream(
        trackId: String,
        title: String,
        artist: String,
        durationSecHint: Int,
        maxHeight: Int,
    ): ResolvedMusicVideoStream? {
        val readyAuth = runCatching {
            PlaybackDataResolver.ensureVisitorDataReady(
                videoId = trackId,
                authState = YouTube.currentPlaybackAuthState(),
                reason = "music_video",
            )
        }.getOrElse { YouTube.currentPlaybackAuthState() }

        // 1. Check via WEB_REMIX metadata if trackId itself is already an OMV/UGC music video
        if (isAlreadyMusicVideo(trackId, readyAuth)) {
            val direct = fetchBestVideoFormatForId(trackId, maxHeight, readyAuth)
            if (direct != null) return direct.copy(sourceTrackId = trackId)
        }

        // 2. Search YouTube Music Videos (`FILTER_VIDEO`) with Mochy's ranked candidate scoring
        val cleanTitle = cleanSearchToken(title)
        val cleanArtist = artist.split(",", "&", "•").firstOrNull()?.trim().orEmpty()
        val queries = buildList {
            if (cleanTitle.isNotBlank() && cleanArtist.isNotBlank()) {
                add("$cleanTitle $cleanArtist")
                add("$cleanTitle $cleanArtist official video")
            } else if (cleanTitle.isNotBlank()) {
                add("$cleanTitle official music video")
            }
        }

        val candidateIds = LinkedHashSet<String>()
        for (query in queries) {
            val items = runCatching {
                YouTube.search(query, SearchFilter.FILTER_VIDEO).getOrNull()?.items.orEmpty()
            }.getOrDefault(emptyList())

            val rankedSongs = items
                .filterIsInstance<SongItem>()
                .sortedByDescending { item ->
                    var score = 0
                    val mvType = item.endpoint?.watchEndpointMusicSupportedConfigs?.watchEndpointMusicConfig?.musicVideoType
                    if (mvType == MUSIC_VIDEO_TYPE_OMV) score += 50
                    else if (mvType == MUSIC_VIDEO_TYPE_UGC) score += 25
                    val lower = item.title.lowercase(Locale.ROOT)
                    if ("official" in lower) score += 15
                    if ("karaoke" in lower || "1 hour" in lower || "slowed" in lower) score -= 40
                    val dur = item.duration
                    if (durationSecHint > 0 && dur != null) {
                        val diff = abs(dur - durationSecHint)
                        when {
                            diff <= 15 -> score += 25
                            diff <= 60 -> score += 10
                            diff > 180 -> score -= 35
                        }
                    }
                    score
                }

            for (song in rankedSongs) {
                if (song.id.isNotBlank()) {
                    candidateIds.add(song.id)
                }
            }
            for (other in items) {
                if (other.id.isNotBlank()) {
                    candidateIds.add(other.id)
                }
            }
            if (candidateIds.size >= 3) break
        }

        for (candidateId in candidateIds.take(4)) {
            val matched = fetchBestVideoFormatForId(candidateId, maxHeight, readyAuth)
            if (matched != null) {
                return matched.copy(sourceTrackId = trackId)
            }
        }

        // 3. Final fallback: try trackId directly in case it has playable non-square video streams
        return fetchBestVideoFormatForId(trackId, maxHeight, readyAuth)?.copy(sourceTrackId = trackId)
    }

    private suspend fun fetchBestVideoFormatForId(
        videoId: String,
        maxHeight: Int,
        baseAuthState: moe.rukamori.archivetune.innertube.PlaybackAuthState,
    ): ResolvedMusicVideoStream? {
        val authState = runCatching {
            PlaybackDataResolver.ensureVisitorDataReady(
                videoId = videoId,
                authState = baseAuthState,
                reason = "music_video_candidate",
            )
        }.getOrDefault(baseAuthState)

        val signatureTs = PlaybackStreamUrlDecipher.getSignatureTimestampOrNull(videoId)
        val clients = listOf(
            YouTubeClient.VISIONOS,
            YouTubeClient.IOS,
            YouTubeClient.ANDROID_VR_1_61_48,
            YouTubeClient.ANDROID_VR_1_43_32,
            YouTubeClient.ANDROID_VR_NO_AUTH,
            YouTubeClient.TVHTML5,
            YouTubeClient.WEB_REMIX,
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

            if (response.playabilityStatus.status != "OK") continue

            val adaptiveVideos = response.streamingData?.adaptiveFormats.orEmpty().filter { fmt ->
                !fmt.isAudio &&
                    (fmt.width ?: 0) > 0 &&
                    (fmt.height ?: 0) > 0 &&
                    (fmt.mimeType.startsWith("video/mp4") || fmt.mimeType.startsWith("video/webm"))
            }
            val muxedVideos = response.streamingData?.formats.orEmpty().filter { fmt ->
                (fmt.width ?: 0) > 0 &&
                    (fmt.height ?: 0) > 0 &&
                    (fmt.mimeType.startsWith("video/mp4") || fmt.mimeType.startsWith("video/webm"))
            }

            val allVideoFormats = (adaptiveVideos + muxedVideos)
            if (allVideoFormats.isEmpty()) continue

            val sorted = allVideoFormats.sortedWith(
                compareByDescending<PlayerResponse.StreamingData.Format> { (it.height ?: 0) <= maxHeight }
                    .thenByDescending { !it.mimeType.contains("av01") } // Prefer universal HW AVC1/VP9 over AV1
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

                val valid = runCatching { PlaybackDataResolver.validateStatus(url) }.getOrDefault(true)
                if (!valid) continue

                val expiresSec = response.streamingData?.expiresInSeconds ?: 18_000
                return ResolvedMusicVideoStream(
                    sourceTrackId = videoId,
                    resolvedVideoId = videoId,
                    url = url,
                    userAgent = client.userAgent,
                    width = candidate.width ?: 1280,
                    height = candidate.height ?: 720,
                    hasMuxedAudio = candidate in muxedVideos,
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
    var cropFill by remember { mutableStateOf(true) }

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
            .then(if (status == MusicVideoUiStatus.READY) Modifier.background(Color.Black) else Modifier),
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
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (status == MusicVideoUiStatus.READY) 1f else 0f),
            onRelease = { view ->
                MusicVideoEngine.detachSurface(view)
            },
        )

        DisposableEffect(Unit) {
            onDispose {}
        }

        // Loading HUD pill (keeps cover visible underneath!)
        AnimatedVisibility(
            visible = status == MusicVideoUiStatus.LOADING,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.68f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Loading Official MV…",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Unavailable Retry Pill
        AnimatedVisibility(
            visible = status == MusicVideoUiStatus.UNAVAILABLE,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .clickable { MusicVideoEngine.retry(context) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "MV Unavailable · Tap to Retry",
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Ready HUD: Resolution + Fill/Fit toggle
        AnimatedVisibility(
            visible = status == MusicVideoUiStatus.READY,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                activeResolution?.let { res ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.56f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "${res}p MV",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.56f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                        .clickable {
                            cropFill = !cropFill
                            MusicVideoEngine.setCropMode(cropFill)
                        }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = if (cropFill) "Crop" else "16:9 Fit",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
