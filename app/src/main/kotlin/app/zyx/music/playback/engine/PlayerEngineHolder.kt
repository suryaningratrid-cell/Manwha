/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:Suppress("DEPRECATION")

package app.zyx.music.playback.engine

import app.zyx.music.playback.engine.*

import android.content.Context
import android.os.Handler
import androidx.media3.common.Format
import androidx.media3.common.Player
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DecoderReuseEvaluation
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.FormatHolder
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.audio.AudioRendererEventListener
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.MediaCodecAudioRenderer
import androidx.media3.exoplayer.audio.SilenceSkippingAudioProcessor
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import app.zyx.music.audiodsp.AudioDeck
import app.zyx.music.audiodsp.CrossfadeTarget
import app.zyx.music.audiodsp.CustomEqualizerAudioProcessor
import app.zyx.music.audiodsp.DeckController
import app.zyx.music.audiodsp.DjFilterAudioProcessor
import app.zyx.music.audiodsp.DualForwardingPlayer
import app.zyx.music.audiodsp.DualPlayerRoleHolder
import app.zyx.music.audiodsp.EightDAudioProcessor
import app.zyx.music.audiodsp.LoudnessAudioProcessor
import app.zyx.music.audiodsp.ReverbAudioProcessor
import app.zyx.music.audiodsp.SpatialAudioProcessor
import app.zyx.music.audiodsp.StageAudioProcessor
import app.zyx.music.extensions.setOffloadEnabled
import app.zyx.music.innertube.YouTube
import app.zyx.music.playback.PlaybackConstants
import app.zyx.music.playback.audio.AudioOutputs
import app.zyx.music.playback.audio.PrecisionSink
import app.zyx.music.playback.audio.StreamInspector
import app.zyx.music.playback.audio.pass.AudioPass
import app.zyx.music.playback.audio.pass.PassRouterSink
import app.zyx.music.playback.audio.pass.PassSink
import app.zyx.music.playback.crossmix.CrossmixClockSink
import app.zyx.music.playback.crossmix.CrossmixTransitionAudioProcessor
import app.zyx.music.playback.engine.flacCacheKey
import app.zyx.music.playback.engine.flacStreamCacheKey
import app.zyx.music.playback.engine.ytStreamCacheKey
import app.zyx.music.constants.PlaybackSource
import app.zyx.music.moriextractor.StreamingExtractionManager
import app.zyx.music.playback.resolvers.StreamUrlCache
import app.zyx.music.utils.StreamUrlCache as YouTubeStreamUrlCache
import app.zyx.music.utils.AuthScopedCacheValue
import app.zyx.music.utils.ProxyAuth
import app.zyx.music.utils.StreamClientUtils
import okhttp3.OkHttpClient
import java.net.Proxy
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@UnstableApi
class PlayerEngineHolder {
    lateinit var localPlayer: ExoPlayer
    lateinit var player: Player
    lateinit var controller: DeckController

    val isLocalPlayerInitialized: Boolean get() = ::localPlayer.isInitialized
    val isControllerInitialized: Boolean get() = ::controller.isInitialized
    val activeDeck: AudioDeck get() = controller.activeDeck
    val transitionDeck: AudioDeck? get() = if (isControllerInitialized) controller.transitionDeck else null

    val dualForwardingPlayer: DualForwardingPlayer
        get() = (controller as ExoDeckController).dualForwardingPlayer
    val dualPlayerRoleHolder: DualPlayerRoleHolder
        get() = if (isControllerInitialized) (controller as ExoDeckController).dualPlayerRoleHolder else DualPlayerRoleHolder()
    val secondaryCrossfadePlayer: ExoPlayer?
        get() = if (isControllerInitialized) (controller as? ExoDeckController)?.secondaryCrossfadePlayer else null
    var secondaryCrossfadeTarget: CrossfadeTarget?
        get() = if (isControllerInitialized) (controller as? ExoDeckController)?.secondaryCrossfadeTarget else null
        set(value) { if (isControllerInitialized) (controller as? ExoDeckController)?.secondaryCrossfadeTarget = value }
    val reserveCrossfadePlayer: ExoPlayer?
        get() = if (isControllerInitialized) (controller as? ExoDeckController)?.reserveCrossfadePlayer else null

    val djFilterByPlayer = ConcurrentHashMap<ExoPlayer, DjFilterAudioProcessor>()
    val crossmixProcessorByPlayer = ConcurrentHashMap<ExoPlayer, CrossmixTransitionAudioProcessor>()

    val mediaOkHttpClient: OkHttpClient by lazy {
        OkHttpClient
            .Builder()
            .proxy(YouTube.streamOkHttpProxy)
            .proxyAuthenticator(ProxyAuth.proxyAuthenticator)
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request()
                val host = request.url.host
                val isYouTubeMediaHost =
                    host.endsWith("googlevideo.com") ||
                        host.endsWith("googleusercontent.com") ||
                        host.endsWith("youtube.com") ||
                        host.endsWith("youtube-nocookie.com") ||
                        host.endsWith("ytimg.com")

                if (!isYouTubeMediaHost) return@addInterceptor chain.proceed(request)

                val requestProfile = StreamClientUtils.resolveRequestProfile(request.url)
                chain.proceed(
                    StreamClientUtils
                        .applyRequestProfile(
                            request.newBuilder(),
                            requestProfile,
                        ).build(),
                )
            }.build()
    }

    val extractorMediaOkHttpClient: OkHttpClient by lazy {
        OkHttpClient
            .Builder()
            .proxy(Proxy.NO_PROXY)
            .followRedirects(true)
            .followSslRedirects(true)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request =
                    chain
                        .request()
                        .newBuilder()
                        .header(
                            "User-Agent",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36",
                        ).header("Accept", "*/*")
                        .build()
                chain.proceed(request)
            }.build()
    }

    fun evictMediaConnectionPools() {
        runCatching { mediaOkHttpClient.connectionPool.evictAll() }
        runCatching { extractorMediaOkHttpClient.connectionPool.evictAll() }
    }

    val losslessUrlCache = StreamUrlCache()
    val extractorPlaybackUrlCache = ConcurrentHashMap<String, AuthScopedCacheValue>()
    val remotePlaybackTrackingUrlCache = ConcurrentHashMap<String, String>()
    val contentLengthCache = ConcurrentHashMap<String, Long>()

    fun invalidatePlaybackUrlCache(mediaId: String) {
        YouTubeStreamUrlCache.invalidateCachedStreamUrls(mediaId)
    }

    fun invalidateLosslessUrlCache(mediaId: String) {
        losslessUrlCache.remove(mediaId)
        losslessUrlCache.remove("${mediaId}_${PlaybackSource.YT_MUSIC.name}")
        losslessUrlCache.remove(flacCacheKey(mediaId))
        losslessUrlCache.remove(ytStreamCacheKey(mediaId))
        losslessUrlCache.remove(flacStreamCacheKey(mediaId))
        losslessUrlCache.remove("${mediaId}_${PlaybackSource.FLAC.name}")
    }

    val streamingExtractionManager by lazy {
        StreamingExtractionManager(
            bearerToken = app.zyx.music.BuildConfig.EXTRACTOR_BEARER,
        )
    }

    fun djFilterFor(player: ExoPlayer?): DjFilterAudioProcessor? = player?.let { djFilterByPlayer[it] }

    fun crossmixProcessorFor(player: Player?): CrossmixTransitionAudioProcessor? = player?.let { crossmixProcessorByPlayer[it] }

    fun resetDjFilters(vararg players: ExoPlayer?) {
        for (player in players) {
            djFilterFor(player)?.clearAutomation()
        }
    }

    fun removeDjFilterFromLocalPlayer() {
        runCatching { djFilterByPlayer.remove(localPlayer) }
    }

    fun transferAudioEffects(to: ExoPlayer, listener: Player.Listener) {
        localPlayer.removeListener(listener)
        to.addListener(listener)
    }

    private var lastEffectiveOffloadEnabled: Boolean? = null

    fun updateAudioOffload(enabled: Boolean, crossfadeEnabled: Boolean, passEngaged: Boolean = false) {
        val effectiveEnabled = enabled && !crossfadeEnabled && !passEngaged
        if (lastEffectiveOffloadEnabled == effectiveEnabled) return
        lastEffectiveOffloadEnabled = effectiveEnabled
        runCatching {
            val builder = localPlayer.trackSelectionParameters.buildUpon()
            val audioOffloadPrefsClass = Class.forName("androidx.media3.common.AudioOffloadPreferences")
            val audioOffloadPrefsBuilderClass = Class.forName("androidx.media3.common.AudioOffloadPreferences\$Builder")

            val modeFieldName = if (effectiveEnabled) "AUDIO_OFFLOAD_MODE_ENABLED" else "AUDIO_OFFLOAD_MODE_DISABLED"
            val mode = audioOffloadPrefsClass.getField(modeFieldName).getInt(null)

            val prefsBuilder = audioOffloadPrefsBuilderClass.getDeclaredConstructor().newInstance()
            audioOffloadPrefsBuilderClass.getMethod("setAudioOffloadMode", Int::class.javaPrimitiveType).invoke(prefsBuilder, mode)
            val prefs = audioOffloadPrefsBuilderClass.getMethod("build").invoke(prefsBuilder)

            val setMethod =
                builder.javaClass.methods.firstOrNull { method ->
                    method.name == "setAudioOffloadPreferences" && method.parameterTypes.size == 1
                }
            if (setMethod != null) {
                setMethod.invoke(builder, prefs)
                localPlayer.trackSelectionParameters = builder.build()
            }
        }
        localPlayer.setOffloadEnabled(effectiveEnabled)
    }

    fun createPrimaryLoadControl(): DefaultLoadControl =
        DefaultLoadControl
            .Builder()
            .setBufferDurationsMs(
                PlaybackConstants.PRIMARY_MIN_BUFFER_MS,
                PlaybackConstants.PRIMARY_MAX_BUFFER_MS,
                PlaybackConstants.PRIMARY_BUFFER_FOR_PLAYBACK_MS,
                PlaybackConstants.PRIMARY_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            ).setPrioritizeTimeOverSizeThresholds(true)
            .build()

    fun createCrossfadeLoadControl(): DefaultLoadControl =
        DefaultLoadControl
            .Builder()
            .setBufferDurationsMs(
                PlaybackConstants.CROSSFADE_MIN_BUFFER_MS,
                PlaybackConstants.CROSSFADE_MAX_BUFFER_MS,
                PlaybackConstants.CROSSFADE_MIN_BUFFER_BEFORE_START_MS.toInt(),
                PlaybackConstants.CROSSFADE_MIN_BUFFER_BEFORE_START_MS.toInt(),
            ).setPrioritizeTimeOverSizeThresholds(true)
            .build()

    fun createRenderersFactory(
        context: Context,
        djFilter: DjFilterAudioProcessor,
        customEq: CustomEqualizerAudioProcessor? = null,
        stage: StageAudioProcessor? = null,
        spatial: SpatialAudioProcessor? = null,
        reverb: ReverbAudioProcessor? = null,
        loudness: LoudnessAudioProcessor? = null,
        eightD: EightDAudioProcessor? = null,
        audioOutputs: AudioOutputs? = null,
        audioPass: AudioPass? = null,
        crossmixProcessor: CrossmixTransitionAudioProcessor? = null,
        streamInspector: StreamInspector? = null,
    ) =
        object : DefaultRenderersFactory(context.applicationContext) {
            private var router: PassRouterSink? = null

            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean,
            ): AudioSink {
                val defaultAudioSink = DefaultAudioSink
                    .Builder(context)
                    .setEnableFloatOutput(audioOutputs != null && audioPass != null)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .setAudioProcessorChain(
                        DefaultAudioSink.DefaultAudioProcessorChain(
                            *listOfNotNull(
                                djFilter,
                                customEq,
                                stage,
                                spatial,
                                reverb,
                                loudness,
                                eightD,
                                crossmixProcessor,
                            ).toTypedArray(),
                        ),
                    ).build()

                val baseSink = if (audioOutputs != null && audioPass != null) {
                    val precision = PrecisionSink(defaultAudioSink, audioOutputs, streamInspector)
                    PassRouterSink(precision, PassSink(audioPass), audioPass).also { router = it }
                } else {
                    defaultAudioSink
                }

                return if (crossmixProcessor != null) {
                    CrossmixClockSink(baseSink, crossmixProcessor)
                } else {
                    baseSink
                }
            }

            override fun buildAudioRenderers(
                context: Context,
                extensionRendererMode: Int,
                mediaCodecSelector: MediaCodecSelector,
                enableDecoderFallback: Boolean,
                audioSink: AudioSink,
                eventHandler: Handler,
                eventListener: AudioRendererEventListener,
                out: ArrayList<Renderer>,
            ) {
                val songs = router
                out.add(
                    object : MediaCodecAudioRenderer(
                        context,
                        codecAdapterFactory,
                        mediaCodecSelector,
                        enableDecoderFallback,
                        eventHandler,
                        eventListener,
                        audioSink,
                    ) {
                        override fun onInputFormatChanged(formatHolder: FormatHolder): DecoderReuseEvaluation? {
                            songs?.sourceFormat = formatHolder.format
                            streamInspector?.onSourceFormatChanged(formatHolder.format)
                            return super.onInputFormatChanged(formatHolder)
                        }
                    },
                )
            }
        }.apply {
            setEnableDecoderFallback(true)
        }

    fun releaseReserveAndTransitionDecks() {
        if (isControllerInitialized) {
            (controller as? ExoDeckController)?.releaseReserveDeck()
            (controller as? ExoDeckController)?.releaseTransitionDeck()
        }
    }

    fun releasePlayer() {
        player.release()
    }
}
