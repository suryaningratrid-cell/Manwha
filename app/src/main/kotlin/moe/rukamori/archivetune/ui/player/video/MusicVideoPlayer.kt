/*
 * Noctyra Music (2026)
 * BitChord Music Video Playback Engine, 1MB Chunked Range DataSource & Fullscreen Cinema Stage
 * Ported & unified from BitChord (kushagrasinghx/BitChord), SimpMusic (maxrave-dev/SimpMusic),
 * and Mochy-Music YouTubeVideoLookup (realidkroo/Mochy-Music) — GPL-3.0.
 */

package moe.rukamori.archivetune.ui.player.video

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Matrix
import android.net.Uri
import android.view.TextureView
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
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
import moe.rukamori.archivetune.R
import moe.rukamori.archivetune.constants.MusicVideoMaxHeightKey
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
import moe.rukamori.archivetune.utils.rememberPreference
import moe.rukamori.archivetune.utils.resolver.PlaybackStreamUrlDecipher
import timber.log.Timber
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

const val VIDEO_SURFACE_PRIORITY_MINI = 0
const val VIDEO_SURFACE_PRIORITY_PLAYER = 1
const val VIDEO_SURFACE_PRIORITY_FULLSCREEN = 2

data class ResolvedMusicVideoStream(
    val sourceTrackId: String,
    val resolvedVideoId: String,
    val url: String,
    val userAgent: String,
    val width: Int,
    val height: Int,
    val contentLength: Long?,
    val hasMuxedAudio: Boolean,
    val expiresAtMs: Long,
)

enum class MusicVideoUiStatus {
    IDLE,
    LOADING,
    READY,
    UNAVAILABLE,
}

/**
 * BitChord 1 MB Range-Chunked DataSource (`kushagrasinghx/BitChord` `ChunkedVideoDataSource`).
 * Splits adaptive YouTube video streams with known `clen` into sequential 1 MB `Range: bytes=start-end`
 * HTTP requests so YouTube CDN treats every chunk as an initial burst with zero bandwidth throttling.
 */
@OptIn(UnstableApi::class)
private class BitChordChunkedDataSource(
    private val upstreamFactory: DataSource.Factory,
    private val fallbackContentLength: Long?,
) : DataSource {
    companion object {
        private const val CHUNK_SIZE_BYTES = 1_048_576L // 1 MB
    }

    private var currentDataSource: DataSource? = null
    private var baseDataSpec: DataSpec? = null
    private var totalStreamBytes: Long = C.LENGTH_UNSET.toLong()
    private var nextPosition: Long = 0L
    private var endOffsetExclusive: Long = C.LENGTH_UNSET.toLong()
    private var chunkRemaining: Long = 0L
    private val transferListeners = mutableListOf<TransferListener>()

    override fun addTransferListener(transferListener: TransferListener) {
        transferListeners.add(transferListener)
        currentDataSource?.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        baseDataSpec = dataSpec
        nextPosition = dataSpec.position

        val clenFromUri = runCatching { dataSpec.uri.getQueryParameter("clen")?.toLongOrNull() }.getOrNull()
        val knownTotal = clenFromUri ?: fallbackContentLength

        if (knownTotal == null || knownTotal <= 0L) {
            // Unknown length (e.g., HLS/live): pass directly to upstream without sub-chunking
            val ds = createDelegate()
            currentDataSource = ds
            chunkRemaining = C.LENGTH_UNSET.toLong()
            totalStreamBytes = C.LENGTH_UNSET.toLong()
            return ds.open(dataSpec)
        }

        totalStreamBytes = knownTotal
        endOffsetExclusive = if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
            min(knownTotal, dataSpec.position + dataSpec.length)
        } else {
            knownTotal
        }

        val overallRemaining = (endOffsetExclusive - nextPosition).coerceAtLeast(0L)
        if (overallRemaining == 0L) return 0L

        openNextChunk()
        return overallRemaining
    }

    private fun createDelegate(): DataSource =
        upstreamFactory.createDataSource().also { ds ->
            for (l in transferListeners) ds.addTransferListener(l)
        }

    private fun openNextChunk(): Boolean {
        currentDataSource?.let { runCatching { it.close() } }
        currentDataSource = null

        val spec = baseDataSpec ?: return false
        if (endOffsetExclusive != C.LENGTH_UNSET.toLong() && nextPosition >= endOffsetExclusive) {
            return false
        }

        val maxWanted = if (endOffsetExclusive != C.LENGTH_UNSET.toLong()) {
            endOffsetExclusive - nextPosition
        } else {
            CHUNK_SIZE_BYTES
        }
        val requestLen = min(CHUNK_SIZE_BYTES, maxWanted)
        if (requestLen <= 0L) return false

        val subSpec = spec.buildUpon()
            .setPosition(nextPosition)
            .setLength(requestLen)
            .build()

        val ds = createDelegate()
        val opened = ds.open(subSpec)
        currentDataSource = ds
        chunkRemaining = if (opened != C.LENGTH_UNSET.toLong()) opened else requestLen
        return true
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0

        if (totalStreamBytes == C.LENGTH_UNSET.toLong()) {
            val ds = currentDataSource ?: return C.RESULT_END_OF_INPUT
            return ds.read(buffer, offset, length)
        }

        if (endOffsetExclusive != C.LENGTH_UNSET.toLong() && nextPosition >= endOffsetExclusive) {
            return C.RESULT_END_OF_INPUT
        }

        if (currentDataSource == null || chunkRemaining <= 0L) {
            if (!openNextChunk()) return C.RESULT_END_OF_INPUT
        }

        val ds = currentDataSource ?: return C.RESULT_END_OF_INPUT
        val toRead = min(length.toLong(), chunkRemaining).toInt()
        val bytesRead = ds.read(buffer, offset, toRead)
        if (bytesRead == C.RESULT_END_OF_INPUT) {
            chunkRemaining = 0L
            if (!openNextChunk()) return C.RESULT_END_OF_INPUT
            val retryDs = currentDataSource ?: return C.RESULT_END_OF_INPUT
            val retryToRead = min(length.toLong(), chunkRemaining).toInt()
            val retryRead = retryDs.read(buffer, offset, retryToRead)
            if (retryRead > 0) {
                nextPosition += retryRead
                chunkRemaining -= retryRead
            }
            return retryRead
        }

        if (bytesRead > 0) {
            nextPosition += bytesRead
            chunkRemaining -= bytesRead
        }
        return bytesRead
    }

    override fun getUri(): Uri? = currentDataSource?.uri ?: baseDataSpec?.uri

    override fun close() {
        currentDataSource?.let { runCatching { it.close() } }
        currentDataSource = null
        chunkRemaining = 0L
    }
}

@OptIn(UnstableApi::class)
object MusicVideoEngine {
    private const val TAG = "NoctyraMusicVideo"
    private const val SYNC_INTERVAL_MS = 250L
    private const val IGNORE_DRIFT_MS = 45L
    private const val SEEK_DRIFT_MS = 500L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private data class SurfaceSlot(val priority: Int, val view: TextureView)
    private val surfaceStack = mutableListOf<SurfaceSlot>()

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
    private var fullscreenCropToFill: Boolean = false

    private var currentVideoWidth: Int = 1280
    private var currentVideoHeight: Int = 720

    private val streamCache = LinkedHashMap<String, ResolvedMusicVideoStream>()

    private val _status = MutableStateFlow(MusicVideoUiStatus.IDLE)
    val status: StateFlow<MusicVideoUiStatus> = _status.asStateFlow()

    private val _activeResolution = MutableStateFlow<Int?>(null)
    val activeResolution: StateFlow<Int?> = _activeResolution.asStateFlow()

    private val _aspectRatio = MutableStateFlow(16f / 9f)
    val aspectRatio: StateFlow<Float> = _aspectRatio.asStateFlow()

    private val _isFullscreenOpen = MutableStateFlow(false)
    val isFullscreenOpen: StateFlow<Boolean> = _isFullscreenOpen.asStateFlow()

    private val _isQualitySheetOpen = MutableStateFlow(false)
    val isQualitySheetOpen: StateFlow<Boolean> = _isQualitySheetOpen.asStateFlow()

    fun openFullscreen() {
        _isFullscreenOpen.value = true
    }

    fun closeFullscreen() {
        _isFullscreenOpen.value = false
    }

    fun openQualitySheet() {
        _isQualitySheetOpen.value = true
    }

    fun closeQualitySheet() {
        _isQualitySheetOpen.value = false
    }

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
                _status.value = MusicVideoUiStatus.READY
                activeSurface?.let(::applySurfaceTransform)
                syncNow()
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

    fun setCropMode(crop: Boolean, fullscreen: Boolean = false) {
        if (fullscreen) {
            fullscreenCropToFill = crop
        } else {
            cropToFill = crop
        }
        activeSurface?.let(::applySurfaceTransform)
    }

    private fun currentTopPriority(): Int =
        surfaceStack.maxOfOrNull { it.priority } ?: VIDEO_SURFACE_PRIORITY_PLAYER

    private fun applySurfaceTransform(view: TextureView) {
        val viewW = view.width.toFloat()
        val viewH = view.height.toFloat()
        if (viewW <= 0f || viewH <= 0f || currentVideoWidth <= 0 || currentVideoHeight <= 0) return

        val videoRatio = currentVideoWidth.toFloat() / currentVideoHeight.toFloat()
        val viewRatio = viewW / viewH
        val useCrop = if (currentTopPriority() >= VIDEO_SURFACE_PRIORITY_FULLSCREEN) {
            fullscreenCropToFill
        } else {
            cropToFill
        }

        val scaleX: Float
        val scaleY: Float
        if (useCrop) {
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
        val clampedHeight = maxHeight.coerceIn(360, 1080)
        val changed =
            videoWanted != enabled ||
                requestedTrackId != cleanTrackId ||
                maxHeightCap != clampedHeight

        videoWanted = enabled
        requestedTrackId = cleanTrackId
        requestedTitle = title
        requestedArtist = artist
        maxHeightCap = clampedHeight

        if (!enabled || cleanTrackId == null) {
            _isFullscreenOpen.value = false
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

    fun attachSurface(
        context: Context,
        view: TextureView,
        priority: Int = VIDEO_SURFACE_PRIORITY_PLAYER,
    ) {
        surfaceStack.removeAll { it.view === view }
        surfaceStack.add(SurfaceSlot(priority = priority, view = view))
        view.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            if (v === activeSurface) {
                (v as? TextureView)?.let(::applySurfaceTransform)
            }
        }
        rebindHighestPrioritySurface(context.applicationContext)
    }

    fun detachSurface(view: TextureView) {
        val wasActive = activeSurface === view
        surfaceStack.removeAll { it.view === view }
        if (wasActive) {
            videoPlayer?.clearVideoTextureView(view)
            val fallback = surfaceStack.maxByOrNull { it.priority }?.view
            activeSurface = fallback
            if (fallback != null) {
                videoPlayer?.setVideoTextureView(fallback)
                applySurfaceTransform(fallback)
                syncNow()
            } else {
                stopSyncLoop()
                videoPlayer?.pause()
            }
        }
    }

    private fun rebindHighestPrioritySurface(appContext: Context) {
        val winner = surfaceStack.maxByOrNull { it.priority }?.view ?: return
        val exo = ensureVideoPlayer(appContext)
        if (activeSurface !== winner) {
            activeSurface?.let { exo.clearVideoTextureView(it) }
            activeSurface = winner
            exo.setVideoTextureView(winner)
        }
        applySurfaceTransform(winner)
        if (videoWanted && requestedTrackId != null) {
            if (_status.value != MusicVideoUiStatus.READY || exo.playbackState == Player.STATE_IDLE) {
                loadForCurrentTrack(appContext)
            } else {
                startSyncLoop()
                syncNow()
            }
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
        val requestedCap = maxHeightCap

        loadJob = scope.launch {
            val resolved = withContext(Dispatchers.IO) {
                resolveMusicVideoStream(
                    trackId = trackId,
                    title = titleSnapshot,
                    artist = artistSnapshot,
                    durationSecHint = durationSecHint,
                    maxHeight = requestedCap,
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
        _activeResolution.value = stream.height
        activeSurface?.let {
            exo.setVideoTextureView(it)
            applySurfaceTransform(it)
        }

        val okHttpFactory = OkHttpDataSource.Factory(sharedVideoHttpClient)
            .setUserAgent(stream.userAgent)
        val chunkedFactory = DataSource.Factory {
            BitChordChunkedDataSource(
                upstreamFactory = okHttpFactory,
                fallbackContentLength = stream.contentLength,
            )
        }
        val mediaSource = DefaultMediaSourceFactory(chunkedFactory)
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

    private suspend fun inspectTrackMvType(
        trackId: String,
        authState: moe.rukamori.archivetune.innertube.PlaybackAuthState,
    ): Pair<Boolean, Boolean> {
        val meta = runCatching {
            YouTube.player(
                videoId = trackId,
                playlistId = null,
                client = YouTubeClient.WEB_REMIX,
                setLogin = authState.hasPlaybackLoginContext,
                authState = authState,
            ).getOrNull()
        }.getOrNull() ?: return (false to false)
        val mvType = meta.videoDetails?.musicVideoType
        if (mvType == MUSIC_VIDEO_TYPE_ATV) return (false to true)
        if (mvType == MUSIC_VIDEO_TYPE_OMV || mvType == MUSIC_VIDEO_TYPE_UGC) return (true to false)
        val author = meta.videoDetails?.author.orEmpty()
        val isTopic = author.endsWith(" - Topic", ignoreCase = true)
        return ((!isTopic && mvType != null) to isTopic)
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

        val (isOfficialMv, isStaticAtv) = inspectTrackMvType(trackId, readyAuth)

        // 1. If trackId itself is already an OMV/UGC music video, stream directly!
        if (isOfficialMv) {
            val direct = fetchBestVideoFormatForId(trackId, maxHeight, readyAuth, rejectSquareStatic = false)
            if (direct != null) return direct.copy(sourceTrackId = trackId)
        }

        // 2. Search YouTube Music Videos (`FILTER_VIDEO`) with BitChord/Mochy ranked candidate scoring
        val cleanTitle = cleanSearchToken(title)
        val cleanArtist = artist.split(",", "&", "•").firstOrNull()?.trim().orEmpty()
        val queries = buildList {
            if (cleanTitle.isNotBlank() && cleanArtist.isNotBlank()) {
                add("$cleanTitle $cleanArtist official music video")
                add("$cleanTitle $cleanArtist")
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
                    if (mvType == MUSIC_VIDEO_TYPE_OMV) score += 55
                    else if (mvType == MUSIC_VIDEO_TYPE_UGC) score += 25
                    else if (mvType == MUSIC_VIDEO_TYPE_ATV) score -= 80
                    val lower = item.title.lowercase(Locale.ROOT)
                    if ("official" in lower) score += 18
                    if ("karaoke" in lower || "1 hour" in lower || "slowed" in lower) score -= 45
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
                val mvType = song.endpoint?.watchEndpointMusicSupportedConfigs?.watchEndpointMusicConfig?.musicVideoType
                if (song.id.isNotBlank() && mvType != MUSIC_VIDEO_TYPE_ATV) {
                    candidateIds.add(song.id)
                }
            }
            for (other in items) {
                if (other.id.isNotBlank() && other !is SongItem) {
                    candidateIds.add(other.id)
                }
            }
            if (candidateIds.size >= 4) break
        }

        for (candidateId in candidateIds.take(4)) {
            val matched = fetchBestVideoFormatForId(candidateId, maxHeight, readyAuth, rejectSquareStatic = true)
            if (matched != null) {
                return matched.copy(sourceTrackId = trackId)
            }
        }

        // 3. Final fallback: only use trackId if it is NOT a static square ATV "- Topic" cover
        if (!isStaticAtv) {
            return fetchBestVideoFormatForId(trackId, maxHeight, readyAuth, rejectSquareStatic = true)
                ?.copy(sourceTrackId = trackId)
        }
        return null
    }

    private suspend fun fetchBestVideoFormatForId(
        videoId: String,
        maxHeight: Int,
        baseAuthState: moe.rukamori.archivetune.innertube.PlaybackAuthState,
        rejectSquareStatic: Boolean,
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
            if (rejectSquareStatic && response.videoDetails?.musicVideoType == MUSIC_VIDEO_TYPE_ATV) {
                continue
            }

            val adaptiveVideos = response.streamingData?.adaptiveFormats.orEmpty().filter { fmt ->
                val w = fmt.width ?: 0
                val h = fmt.height ?: 0
                val aspect = if (h > 0) w.toFloat() / h.toFloat() else 0f
                !fmt.isAudio &&
                    w > 0 &&
                    h > 0 &&
                    (!rejectSquareStatic || aspect >= 1.15f || aspect <= 0.85f) &&
                    (fmt.mimeType.startsWith("video/mp4") || fmt.mimeType.startsWith("video/webm"))
            }
            val muxedVideos = response.streamingData?.formats.orEmpty().filter { fmt ->
                val w = fmt.width ?: 0
                val h = fmt.height ?: 0
                val aspect = if (h > 0) w.toFloat() / h.toFloat() else 0f
                w > 0 &&
                    h > 0 &&
                    (!rejectSquareStatic || aspect >= 1.15f || aspect <= 0.85f) &&
                    (fmt.mimeType.startsWith("video/mp4") || fmt.mimeType.startsWith("video/webm"))
            }

            val allVideoFormats = (adaptiveVideos + muxedVideos)
            if (allVideoFormats.isEmpty()) continue

            val sorted = allVideoFormats.sortedWith(
                compareByDescending<PlayerResponse.StreamingData.Format> { (it.height ?: 0) <= maxHeight }
                    .thenByDescending { !it.mimeType.contains("av01") } // Prefer HW AVC1/VP9 over AV1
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
                    contentLength = candidate.contentLength,
                    hasMuxedAudio = candidate in muxedVideos,
                    expiresAtMs = System.currentTimeMillis() + (expiresSec * 1000L) - 60_000L,
                )
            }
        }
        return null
    }
}

@Composable
fun FullscreenCornersGlyph(
    isExit: Boolean = false,
    tint: Color = Color.White,
    iconSize: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val arm = w * 0.28f
        val pad = w * 0.12f
        val sw = (w * 0.12f).coerceAtLeast(2f)

        if (!isExit) {
            // Top-left
            drawLine(tint, Offset(pad, pad + arm), Offset(pad, pad), sw, StrokeCap.Round)
            drawLine(tint, Offset(pad, pad), Offset(pad + arm, pad), sw, StrokeCap.Round)
            // Top-right
            drawLine(tint, Offset(w - pad - arm, pad), Offset(w - pad, pad), sw, StrokeCap.Round)
            drawLine(tint, Offset(w - pad, pad), Offset(w - pad, pad + arm), sw, StrokeCap.Round)
            // Bottom-left
            drawLine(tint, Offset(pad, h - pad - arm), Offset(pad, h - pad), sw, StrokeCap.Round)
            drawLine(tint, Offset(pad, h - pad), Offset(pad + arm, h - pad), sw, StrokeCap.Round)
            // Bottom-right
            drawLine(tint, Offset(w - pad - arm, h - pad), Offset(w - pad, h - pad), sw, StrokeCap.Round)
            drawLine(tint, Offset(w - pad, h - pad - arm), Offset(w - pad, h - pad), sw, StrokeCap.Round)
        } else {
            // Inward exit-fullscreen corners
            drawLine(tint, Offset(pad, pad + arm), Offset(pad + arm, pad + arm), sw, StrokeCap.Round)
            drawLine(tint, Offset(pad + arm, pad), Offset(pad + arm, pad + arm), sw, StrokeCap.Round)
            drawLine(tint, Offset(w - pad - arm, pad), Offset(w - pad - arm, pad + arm), sw, StrokeCap.Round)
            drawLine(tint, Offset(w - pad, pad + arm), Offset(w - pad - arm, pad + arm), sw, StrokeCap.Round)
            drawLine(tint, Offset(pad, h - pad - arm), Offset(pad + arm, h - pad - arm), sw, StrokeCap.Round)
            drawLine(tint, Offset(pad + arm, h - pad), Offset(pad + arm, h - pad - arm), sw, StrokeCap.Round)
            drawLine(tint, Offset(w - pad - arm, h - pad), Offset(w - pad - arm, h - pad - arm), sw, StrokeCap.Round)
            drawLine(tint, Offset(w - pad, h - pad - arm), Offset(w - pad - arm, h - pad - arm), sw, StrokeCap.Round)
        }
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
    surfacePriority: Int = VIDEO_SURFACE_PRIORITY_PLAYER,
    showOverlayHud: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val status by MusicVideoEngine.status.collectAsState()
    val activeResolution by MusicVideoEngine.activeResolution.collectAsState()
    var cropFill by remember { mutableStateOf(surfacePriority < VIDEO_SURFACE_PRIORITY_FULLSCREEN) }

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
            .then(if (status == MusicVideoUiStatus.READY) Modifier.background(Color.Black) else Modifier)
            .then(
                if (showOverlayHud) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = { MusicVideoEngine.openFullscreen() },
                        )
                    }
                } else {
                    Modifier
                },
            ),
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
                    MusicVideoEngine.attachSurface(ctx, this, priority = surfacePriority)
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

        if (!showOverlayHud) return@Box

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
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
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
                    .background(Color.Black.copy(alpha = 0.76f))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                    .clickable { MusicVideoEngine.retry(context) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "MV Unavailable · Tap to Retry",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        // Ready / Loading HUD: Interactive Quality Chip + Crop/16:9 Fit + Prominent Fullscreen ("Layar Penuh") Button
        AnimatedVisibility(
            visible = status == MusicVideoUiStatus.READY || status == MusicVideoUiStatus.LOADING,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (status == MusicVideoUiStatus.READY) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.68f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .clickable { MusicVideoEngine.openQualitySheet() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "${activeResolution ?: maxHeight}p ▾",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.68f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .clickable {
                                cropFill = !cropFill
                                MusicVideoEngine.setCropMode(cropFill, fullscreen = false)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (cropFill) "Crop" else "16:9 Fit",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.76f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                        .clickable { MusicVideoEngine.openFullscreen() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    FullscreenCornersGlyph(isExit = false, tint = Color.White, iconSize = 12.dp)
                    Text(
                        text = "Layar Penuh",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

private data class VideoQualityOption(
    val height: Int,
    val title: String,
    val subtitle: String,
)

private val VideoQualityOptions = listOf(
    VideoQualityOption(1080, "1080p Full HD", "Maximum crispness · 1 MB BitChord Range stream"),
    VideoQualityOption(720, "720p HD (Recommended)", "Fast instant start · balanced data & battery"),
    VideoQualityOption(480, "480p Standard", "Smooth playback on cellular connections"),
    VideoQualityOption(360, "360p Data Saver", "Lowest bandwidth usage"),
)

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicVideoQualityBottomSheet() {
    val isOpen by MusicVideoEngine.isQualitySheetOpen.collectAsState()
    if (!isOpen) return

    val (maxHeight, onMaxHeightChange) = rememberPreference(MusicVideoMaxHeightKey, defaultValue = 720)
    val activeRes by MusicVideoEngine.activeResolution.collectAsState()

    ModalBottomSheet(
        onDismissRequest = { MusicVideoEngine.closeQualitySheet() },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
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
                Column {
                    Text(
                        text = "Music Video Quality",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (activeRes != null) {
                            "Currently streaming ${activeRes}p · 1 MB Range Engine"
                        } else {
                            "Select max resolution cap"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            VideoQualityOptions.forEach { opt ->
                val selected = maxHeight == opt.height
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                        )
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            },
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable {
                            onMaxHeightChange(opt.height)
                            MusicVideoEngine.closeQualitySheet()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = opt.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = opt.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (selected) {
                        Text(
                            text = "ACTIVE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

private fun Context.findHostActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun formatVideoTimeMs(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}

/**
 * BitChord Landscape Fullscreen Cinema Video Player Overlay.
 * Shares the live ExoPlayer via priority TextureView handoff (`VIDEO_SURFACE_PRIORITY_FULLSCREEN = 2`)
 * so entering and exiting fullscreen has zero frame drops and zero re-buffering.
 */
@Composable
fun FullscreenMusicVideoOverlay(
    primaryPlayer: Player?,
    trackId: String?,
    title: String,
    artist: String,
    accentColor: Color,
) {
    val isOpen by MusicVideoEngine.isFullscreenOpen.collectAsState()
    if (!isOpen) return

    val context = LocalContext.current
    val view = LocalView.current
    val (maxHeight) = rememberPreference(MusicVideoMaxHeightKey, defaultValue = 720)
    val activeRes by MusicVideoEngine.activeResolution.collectAsState()
    val lyricSnap by moe.rukamori.archivetune.floating.FloatingLyricsController.snapshot.collectAsState()

    var hudVisible by remember { mutableStateOf(true) }
    var hudTouchGeneration by remember { mutableIntStateOf(0) }
    var fullscreenZoomCrop by remember { mutableStateOf(false) }
    var landscapeLocked by remember { mutableStateOf(true) }
    var showCinemaLyrics by remember { mutableStateOf(true) }
    var pinchScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var skipFeedbackText by remember { mutableStateOf<String?>(null) }

    var currentPosMs by remember { mutableLongStateOf(primaryPlayer?.currentPosition ?: 0L) }
    var durationMs by remember { mutableLongStateOf((primaryPlayer?.duration ?: 0L).coerceAtLeast(1L)) }
    var isPlaying by remember { mutableStateOf(primaryPlayer?.isPlaying == true) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }

    BackHandler(enabled = true) {
        MusicVideoEngine.closeFullscreen()
    }

    // True Edge-to-Edge Immersive Fullscreen ("Full Layar"):
    // Hides system status + navigation bars, expands into display cutouts, and locks chosen orientation!
    DisposableEffect(context, view, landscapeLocked) {
        val activity = context.findHostActivity()
        val window = activity?.window
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = if (landscapeLocked) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        val prevCutoutMode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P && window != null) {
            window.attributes.layoutInDisplayCutoutMode
        } else {
            0
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P && window != null) {
            val lp = window.attributes
            lp.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = lp
        }
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        MusicVideoEngine.setCropMode(fullscreenZoomCrop, fullscreen = true)

        onDispose {
            activity?.requestedOrientation = prevOrientation
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P && window != null) {
                val lp = window.attributes
                lp.layoutInDisplayCutoutMode = prevCutoutMode
                window.attributes = lp
            }
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Poll primary audio player clock for smooth scrub bar, subtitles & play/pause state
    LaunchedEffect(primaryPlayer) {
        while (isActive) {
            if (primaryPlayer != null) {
                isPlaying = primaryPlayer.isPlaying
                durationMs = primaryPlayer.duration.coerceAtLeast(1L)
                if (!isScrubbing) {
                    currentPosMs = primaryPlayer.currentPosition.coerceAtLeast(0L)
                }
            }
            delay(100L)
        }
    }

    // 3.5s auto-hide HUD timer while playing
    LaunchedEffect(hudVisible, hudTouchGeneration, isPlaying, isScrubbing) {
        if (hudVisible && isPlaying && !isScrubbing) {
            delay(3500L)
            hudVisible = false
        }
    }

    LaunchedEffect(skipFeedbackText) {
        if (skipFeedbackText != null) {
            delay(650L)
            skipFeedbackText = null
        }
    }

    val activeCinemaLyric = remember(lyricSnap.lyrics, lyricSnap.isSynced, lyricSnap.syncOffsetMs, currentPosMs / 100L) {
        if (!lyricSnap.isSynced || lyricSnap.lyrics.isEmpty()) {
            null
        } else {
            val adjPos = (currentPosMs + lyricSnap.syncOffsetMs).coerceAtLeast(0L)
            var found: String? = null
            for (entry in lyricSnap.lyrics) {
                if (entry.time <= adjPos) {
                    if (entry.text.isNotBlank()) found = entry.text
                } else {
                    break
                }
            }
            found
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(primaryPlayer) {
                detectTapGestures(
                    onTap = {
                        hudVisible = !hudVisible
                        hudTouchGeneration++
                    },
                    onDoubleTap = { offset ->
                        val p = primaryPlayer ?: return@detectTapGestures
                        val delta = if (offset.x < size.width * 0.45f) -10_000L else 10_000L
                        val target = (p.currentPosition + delta).coerceIn(0L, p.duration.coerceAtLeast(0L))
                        p.seekTo(target)
                        currentPosMs = target
                        skipFeedbackText = if (delta < 0) "⏪ −10s" else "+10s ⏩"
                        hudTouchGeneration++
                    },
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (pinchScale * zoom).coerceIn(1f, 3f)
                    pinchScale = nextScale
                    if (nextScale <= 1.02f) {
                        panOffset = Offset.Zero
                    } else {
                        val maxX = size.width * (nextScale - 1f) * 0.5f
                        val maxY = size.height * (nextScale - 1f) * 0.5f
                        panOffset = Offset(
                            x = (panOffset.x + pan.x).coerceIn(-maxX, maxX),
                            y = (panOffset.y + pan.y).coerceIn(-maxY, maxY),
                        )
                    }
                }
            },
    ) {
        MusicVideoSurface(
            primaryPlayer = primaryPlayer,
            enabled = true,
            trackId = trackId,
            title = title,
            artist = artist,
            maxHeight = maxHeight,
            surfacePriority = VIDEO_SURFACE_PRIORITY_FULLSCREEN,
            showOverlayHud = false,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = pinchScale
                    scaleY = pinchScale
                    translationX = panOffset.x
                    translationY = panOffset.y
                },
        )

        // Synced Cinema Lyric Subtitle Pill (`Mochy VideoModeLyrics`)
        AnimatedVisibility(
            visible = showCinemaLyrics && !activeCinemaLyric.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 28.dp, vertical = if (hudVisible) 92.dp else 28.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = activeCinemaLyric.orEmpty(),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Double-tap skip badge
        AnimatedVisibility(
            visible = skipFeedbackText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(
                    text = skipFeedbackText.orEmpty(),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // Cinema HUD Overlay
        AnimatedVisibility(
            visible = hudVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.68f),
                            0.30f to Color.Transparent,
                            0.70f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.76f),
                        ),
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                // Top Bar: Back + Title/Artist + Quality + Fit/Zoom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                .clickable { MusicVideoEngine.closeFullscreen() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.arrow_back),
                                contentDescription = "Exit Fullscreen",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = artist,
                                color = Color.White.copy(alpha = 0.74f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (showCinemaLyrics) accentColor.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                                .clickable {
                                    hudTouchGeneration++
                                    showCinemaLyrics = !showCinemaLyrics
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "CC Lirik",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                                .clickable {
                                    hudTouchGeneration++
                                    landscapeLocked = !landscapeLocked
                                    pinchScale = 1f
                                    panOffset = Offset.Zero
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = if (landscapeLocked) "Lanskap" else "Potret",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                                .clickable {
                                    hudTouchGeneration++
                                    MusicVideoEngine.openQualitySheet()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "${activeRes ?: maxHeight}p ▾",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                                .clickable {
                                    hudTouchGeneration++
                                    if (pinchScale > 1.05f) {
                                        pinchScale = 1f
                                        panOffset = Offset.Zero
                                    } else {
                                        fullscreenZoomCrop = !fullscreenZoomCrop
                                        MusicVideoEngine.setCropMode(fullscreenZoomCrop, fullscreen = true)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = when {
                                    pinchScale > 1.05f -> "%.1fx Reset".format(pinchScale)
                                    fullscreenZoomCrop -> "Isi Layar"
                                    else -> "16:9 Fit"
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                // Center Transport: Prev | -10s | Play/Pause | +10s | Next
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.50f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable {
                                hudTouchGeneration++
                                val p = primaryPlayer ?: return@clickable
                                if (p.currentPosition > 3_500L) p.seekTo(0L) else p.seekToPreviousMediaItem()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.skip_previous),
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.50f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable {
                                hudTouchGeneration++
                                val p = primaryPlayer ?: return@clickable
                                val target = (p.currentPosition - 10_000L).coerceAtLeast(0L)
                                p.seekTo(target)
                                currentPosMs = target
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("−10s", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.88f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                            .clickable {
                                hudTouchGeneration++
                                val p = primaryPlayer ?: return@clickable
                                if (p.isPlaying) p.pause() else p.play()
                                isPlaying = !isPlaying
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.50f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable {
                                hudTouchGeneration++
                                val p = primaryPlayer ?: return@clickable
                                val target = (p.currentPosition + 10_000L).coerceAtMost(p.duration.coerceAtLeast(0L))
                                p.seekTo(target)
                                currentPosMs = target
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("+10s", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.50f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable {
                                hudTouchGeneration++
                                primaryPlayer?.seekToNextMediaItem()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.skip_next),
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Bottom Scrub Bar + Timestamps + Exit Fullscreen
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                ) {
                    val progressFraction = if (isScrubbing) {
                        scrubFraction
                    } else {
                        (currentPosMs.toFloat() / durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                    }

                    Slider(
                        value = progressFraction,
                        onValueChange = { next ->
                            isScrubbing = true
                            scrubFraction = next
                            hudTouchGeneration++
                        },
                        onValueChangeFinished = {
                            val target = (scrubFraction * durationMs).toLong()
                            primaryPlayer?.seekTo(target)
                            currentPosMs = target
                            isScrubbing = false
                            hudTouchGeneration++
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = accentColor,
                            inactiveTrackColor = Color.White.copy(alpha = 0.28f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val shownMs = if (isScrubbing) (scrubFraction * durationMs).toLong() else currentPosMs
                        Text(
                            text = "${formatVideoTimeMs(shownMs)} / ${formatVideoTimeMs(durationMs)}",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                                .clickable { MusicVideoEngine.closeFullscreen() },
                            contentAlignment = Alignment.Center,
                        ) {
                            FullscreenCornersGlyph(isExit = true, tint = Color.White, iconSize = 15.dp)
                        }
                    }
                }
            }
        }
    }
}
