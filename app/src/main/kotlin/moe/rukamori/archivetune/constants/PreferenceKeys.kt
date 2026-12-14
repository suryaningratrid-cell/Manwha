/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package moe.rukamori.archivetune.constants

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import java.time.LocalDateTime
import java.time.ZoneOffset

val ShowCodecInfoKey = booleanPreferencesKey("showCodecInfo")
val ShowInlineLyricsKey = booleanPreferencesKey("showInlineLyrics")
val AlbumCoverGlowKey = booleanPreferencesKey("albumCoverGlow")

val LastVibrantColorKey = intPreferencesKey("lastVibrantColor")
val LastDarkMutedColorKey = intPreferencesKey("lastDarkMutedColor")
val LastGradientColorKey = intPreferencesKey("lastGradientColor")

val DynamicThemeKey = booleanPreferencesKey("dynamicTheme")
val AppThemePresetKey = stringPreferencesKey("appThemePreset")
val CustomThemeColorKey = stringPreferencesKey("customThemeColor")
val RandomThemeOnStartupKey = booleanPreferencesKey("randomThemeOnStartup")
val DarkModeKey = stringPreferencesKey("darkMode")
val PureBlackKey = booleanPreferencesKey("pureBlack")
val DisableAnimationsKey = booleanPreferencesKey("disableAnimations")
val DisablePlayerCoverAnimationsKey = booleanPreferencesKey("disablePlayerCoverAnimations")
val MarqueeEnabledKey = booleanPreferencesKey("marqueeEnabled")
val SplashOverlayEnabledKey = booleanPreferencesKey("splashOverlayEnabled")
val SplashShapePreferenceKey = stringPreferencesKey("splashShapePreference")

enum class SplashShapePreference {
    LOGO,
    BOLT,
    RANDOM,
}
val ForceHighRefreshRateKey = booleanPreferencesKey("forceHighRefreshRate")
val ScreenOrientationKey = stringPreferencesKey("screenOrientation")

enum class ScreenOrientation {
    AUTO,
    PORTRAIT,
    LANDSCAPE,
}
val EnableHapticFeedbackKey = booleanPreferencesKey("enableHapticFeedback")
val UseSystemFontKey = booleanPreferencesKey("useSystemFont")
val FontPreferenceKey = stringPreferencesKey("fontPreference")
val CustomFontUriKey = stringPreferencesKey("customFontUri")
val CustomFontNameKey = stringPreferencesKey("customFontName")
val DefaultOpenTabKey = stringPreferencesKey("defaultOpenTab")
val GridItemsSizeKey = stringPreferencesKey("gridItemSize")
val SliderStyleKey = stringPreferencesKey("sliderStyle")
val SwipeToSongKey = booleanPreferencesKey("SwipeToSong")
val PlayerDesignStyleKey = stringPreferencesKey("playerDesignStyle")
val HidePlayerThumbnailKey = booleanPreferencesKey("hidePlayerThumbnail")
val ArchiveTuneCanvasKey = booleanPreferencesKey("archiveTuneCanvas")
val CanvasSourceKey = stringPreferencesKey("canvasSource")
val CropThumbnailToSquareKey = booleanPreferencesKey("cropThumbnailToSquare")

val AodThumbnailShapeKey = stringPreferencesKey("aodThumbnailShape")
val AodThumbnailSizeKey = floatPreferencesKey("aodThumbnailSize")
val AodThumbnailShapeRotationKey = intPreferencesKey("aodThumbnailShapeRotation")
val AodShowThumbnailKey = booleanPreferencesKey("aodShowThumbnail")
val AodShowArtistKey = booleanPreferencesKey("aodShowArtist")
val AodShowAlbumKey = booleanPreferencesKey("aodShowAlbum")
val AodShowProgressKey = booleanPreferencesKey("aodShowProgress")
val AodShowTimeLabelsKey = booleanPreferencesKey("aodShowTimeLabels")
val AodShowControlsKey = booleanPreferencesKey("aodShowControls")
val AodShowExitButtonKey = booleanPreferencesKey("aodShowExitButton")
val AodArtworkGlowKey = booleanPreferencesKey("aodArtworkGlow")
val AodBackgroundStyleKey = stringPreferencesKey("aodBackgroundStyle")
val AodAccentStyleKey = stringPreferencesKey("aodAccentStyle")
val AodContentPositionKey = stringPreferencesKey("aodContentPosition")
val AodTextAlignmentKey = stringPreferencesKey("aodTextAlignment")
val AodControlStyleKey = stringPreferencesKey("aodControlStyle")
val AodControlSizeKey = floatPreferencesKey("aodControlSize")
val AodHorizontalPaddingKey = floatPreferencesKey("aodHorizontalPadding")
val AodVerticalSpacingKey = floatPreferencesKey("aodVerticalSpacing")
val AodTitleMaxLinesKey = intPreferencesKey("aodTitleMaxLines")
val AodAmbientIntensityKey = floatPreferencesKey("aodAmbientIntensity")
val SeekExtraSeconds = booleanPreferencesKey("seekExtraSeconds")
val DisableBlurKey = booleanPreferencesKey("disableBlur")
val BlurRadiusKey = floatPreferencesKey("blurRadius")
val BlurNavBarKey = booleanPreferencesKey("blurNavBar")
val GlassAlphaKey = floatPreferencesKey("glassAlpha")

// Backdrop blur for detail pages
val BackdropEnabledKey = booleanPreferencesKey("backdropEnabled")
val BackdropBlurAmountKey = intPreferencesKey("backdropBlurAmount")
val MiniPlayerLastAnchorKey = intPreferencesKey("miniPlayerLastAnchor")
val MiniPlayerBackgroundStyleKey = stringPreferencesKey("miniPlayerBackgroundStyle")
val HomeBackgroundStyleKey = stringPreferencesKey("homeBackgroundStyle")

val RandomHomeBackgroundOnStartupKey = booleanPreferencesKey("randomHomeBackgroundOnStartup")
val HomeBackgroundParallaxEnabledKey = booleanPreferencesKey("homeBackgroundParallaxEnabled")
val HomeBackgroundParallaxStrengthKey = floatPreferencesKey("homeBackgroundParallaxStrength")
val HomeBackgroundBrightnessKey = floatPreferencesKey("homeBackgroundBrightness")
val GraphicsPresetAppliedKey = booleanPreferencesKey("graphicsPresetApplied")
val RecapDismissedYearKey = intPreferencesKey("recapDismissedYear")

enum class AodThumbnailShape {
    ROUNDED,
    SQUARE,
    CIRCLE,
    PILL,
    ARCH,
    SLANTED,
    DIAMOND,
    PENTAGON,
    TRIANGLE,
    HEART,
    FLOWER,
    CLOVER_4,
    COOKIE_6,
    COOKIE_9,
    SUNNY,
    SOFT_BURST,
    GHOSTISH,
    PIXEL_CIRCLE,
}

enum class AodBackgroundStyle {
    PURE_BLACK,
    SOFT_RADIAL,
    TONAL_EDGE,
    AMBIENT_GLOW,
}

enum class AodAccentStyle {
    MONOCHROME,
    THEME,
}

enum class AodContentPosition {
    TOP,
    CENTER,
    BOTTOM,
}

enum class AodTextAlignment {
    START,
    CENTER,
    END,
}

enum class AodControlStyle {
    FILLED,
    TONAL,
    MINIMAL,
}

enum class SliderStyle {
    Standard,
    Wavy,
    Thick,
    Circular,
    Simple,
}

const val SYSTEM_DEFAULT = "SYSTEM_DEFAULT"

enum class PlaylistSuggestionSource {
    PLAYLIST_TITLE,
    PLAYLIST_CONTENT,
    BOTH,
}

val AppLanguageKey = stringPreferencesKey("appLanguage")
val ContentLanguageKey = stringPreferencesKey("contentLanguage")
val ContentCountryKey = stringPreferencesKey("contentCountry")
val PlaylistSuggestionSourceKey = stringPreferencesKey("playlistSuggestionSource")
val EnableKugouKey = booleanPreferencesKey("enableKugou")
val EnableLrcLibKey = booleanPreferencesKey("enableLrclib")
val EnableBetterLyricsKey = booleanPreferencesKey("enableBetterLyrics")
val EnableYouLyPlusLyricsKey = booleanPreferencesKey("enableYouLyPlusLyrics")
val EnableSimpMusicLyricsKey = booleanPreferencesKey("enableSimpMusicLyrics")
val EnableUnisonLyricsKey = booleanPreferencesKey("enableUnisonLyrics")
val HideExplicitKey = booleanPreferencesKey("hideExplicit")
val HideVideoKey = booleanPreferencesKey("hideVideo")
val AiContentFilterEnabledKey = booleanPreferencesKey("aiContentFilterEnabled")
val AiContentFilterIncludeModerateKey = booleanPreferencesKey("aiContentFilterIncludeModerate")
val AiContentFilterLastUpdatedKey = longPreferencesKey("aiContentFilterLastUpdated")
val ProxyEnabledKey = booleanPreferencesKey("proxyEnabled")
val ProxyHostKey = stringPreferencesKey("proxyHost")
val ProxyPortKey = intPreferencesKey("proxyPort")
val ProxyUsernameKey = stringPreferencesKey("proxyUsername")
val ProxyPasswordKey = stringPreferencesKey("proxyPassword")
val ProxyTypeKey = stringPreferencesKey("proxyType")
val EnableDnsOverHttpsKey = booleanPreferencesKey("enableDnsOverHttps")
val DnsOverHttpsProviderKey = stringPreferencesKey("dnsOverHttpsProvider")
val StreamBypassProxyKey = booleanPreferencesKey("streamBypassProxy")
val IpRotationEnabledKey = booleanPreferencesKey("ipRotationEnabled")
val YtmSyncKey = booleanPreferencesKey("ytmSync")
val ForceSyncOnAccountSwitchKey = booleanPreferencesKey("forceSyncOnAccountSwitch")
val SelectedYtmPlaylistsKey = stringPreferencesKey("ytm_selected_playlists")
val LocalSongsMinDurationSecondsKey = intPreferencesKey("local_songs_min_duration_seconds")
val LocalSongsIncludedFoldersKey = stringSetPreferencesKey("local_songs_included_folders")
val LocalSongsExcludedFoldersKey = stringSetPreferencesKey("local_songs_excluded_folders")
val LocalSongsSortTypeKey = stringPreferencesKey("local_songs_sort_type")
val LocalSongsSortDescendingKey = booleanPreferencesKey("local_songs_sort_descending")

val TogetherDisplayNameKey = stringPreferencesKey("together_display_name")
val TogetherClientIdKey = stringPreferencesKey("together_client_id")
val TogetherDefaultPortKey = intPreferencesKey("together_default_port")
val TogetherAllowGuestsToAddTracksKey = booleanPreferencesKey("together_allow_guests_add_tracks")
val TogetherAllowGuestsToControlPlaybackKey = booleanPreferencesKey("together_allow_guests_control_playback")
val TogetherRequireHostApprovalToJoinKey = booleanPreferencesKey("together_require_host_approval_to_join")
val TogetherLastJoinLinkKey = stringPreferencesKey("together_last_join_link")
val TogetherWelcomeShownKey = booleanPreferencesKey("together_welcome_shown")
val TogetherOnlineServersKey = stringPreferencesKey("togetherOnlineServers")

// ListenBrainz scrobbling
val ListenBrainzEnabledKey = booleanPreferencesKey("listenbrainz_enabled")
val ListenBrainzTokenKey = stringPreferencesKey("listenbrainz_token")

val AiProviderKey = stringPreferencesKey("ai_provider")
val AiCustomEndpointKey = stringPreferencesKey("ai_custom_endpoint")
val AiApiKeyKey = stringPreferencesKey("ai_api_key")
val AiApiValidationStatusKey = stringPreferencesKey("ai_api_validation_status")
val AiSelectedModelKey = stringPreferencesKey("ai_selected_model")
val AiCustomModelKey = stringPreferencesKey("ai_custom_model")

enum class AiProvider {
    CHATGPT,
    GEMINI,
    CLAUDE,
    OPENROUTER,
    CUSTOM,
    NONE,
}

enum class AiApiValidationStatus {
    UNKNOWN,
    SUCCESS,
    FAILED,
}

// Last.fm scrobbling
val LastFMSessionKey = stringPreferencesKey("lastfmSession")
val LastFMUsernameKey = stringPreferencesKey("lastfmUsername")
val LastFMProviderKey = stringPreferencesKey("lastfmProvider")
val LastFMCustomEndpointKey = stringPreferencesKey("lastfmCustomEndpoint")
val LastFMApiKeyOverrideKey = stringPreferencesKey("lastfmApiKeyOverride")
val LastFMSecretOverrideKey = stringPreferencesKey("lastfmSecretOverride")
val EnableLastFMScrobblingKey = booleanPreferencesKey("lastfmScrobblingEnable")
val LastFMUseNowPlaying = booleanPreferencesKey("lastfmUseNowPlaying")
val ScrobbleDelayPercentKey = floatPreferencesKey("scrobbleDelayPercent")
val ScrobbleMinSongDurationKey = intPreferencesKey("scrobbleMinSongDuration")
val ScrobbleDelaySecondsKey = intPreferencesKey("scrobbleDelaySeconds")

enum class LastFmProvider {
    LASTFM,
    LIBREFM,
    CUSTOM,
}

val PlaybackSourceKey = stringPreferencesKey("playbackSource")
val FlacStreamingQualityKey = stringPreferencesKey("flacStreamingQuality")
val FlacDownloadQualityKey = stringPreferencesKey("flacDownloadQuality")
val AudioQualityKey = stringPreferencesKey("audioQuality")

val NetworkMeteredKey = booleanPreferencesKey("networkMetered")
val LowDataModeKey = NetworkMeteredKey

enum class AudioQuality {
    AUTO,
    HIGH,
    HIGHEST,
    LOW,
}

val PlayerStreamClientKey = stringPreferencesKey("playerStreamClient")

enum class PlayerStreamClient {
    ANDROID_VR,
    WEB_REMIX,
    ARCHIVETUNE_EXTRACTOR,
    HI_RES_LOSSLESS,
    IOS,
    TVHTML5,
    ANDROID_MUSIC,
}

val PersistentQueueKey = booleanPreferencesKey("persistentQueue")
val PermanentShuffleKey = booleanPreferencesKey("permanentShuffle")
val SkipSilenceKey = booleanPreferencesKey("skipSilence")
val AudioNormalizationKey = booleanPreferencesKey("audioNormalization")
val AudioOffload = booleanPreferencesKey("audioOffload")
val CrossfadeEnabledKey = booleanPreferencesKey("crossfadeEnabled")
val CrossfadeDurationKey = floatPreferencesKey("crossfadeDuration")
val CrossfadeGaplessKey = booleanPreferencesKey("crossfadeGapless")
val AutomixEnabledKey = booleanPreferencesKey("automixEnabled")
val AutomixTransitionDurationKey = stringPreferencesKey("automixTransitionDuration")

enum class AutomixTransitionDuration(val value: String) {
    AUTO("auto"),
    S4("4"),
    S8("8"),
    S12("12"),
    S16("16"),
    S20("20"),
}

enum class TransitionMode {
    OFF,
    CROSSFADE,
    AUTOMIX,
    CROSSMIX,
}

val TransitionModeKey = stringPreferencesKey("transitionMode")
val CrossmixLengthKey = stringPreferencesKey("crossmixLength")
val CrossmixTempoKey = stringPreferencesKey("crossmixTempo")
val CrossmixStyleKey = stringPreferencesKey("crossmixStyle")
val CrossmixStuntsKey = booleanPreferencesKey("crossmixStunts")
val CrossmixAlwaysMixKey = booleanPreferencesKey("crossmixAlwaysMix")
val SkipBlendKey = booleanPreferencesKey("skipBlend")
val SkipBlendAheadKey = intPreferencesKey("skipBlendAhead")

const val CrossmixStyleAuto = "AUTO"
const val SkipBlendAheadMax = 4

enum class CrossmixLength(val scale: Float) {
    SHORT(0.6f),
    MEDIUM(1f),
    LONG(1.5f),
}

enum class CrossmixTempoMatch(val maxSpeedUp: Float) {
    OFF(0.006f),
    GENTLE(0.04f),
    FULL(0.10f),
}

enum class TransportEffect(val label: String) {
    OFF("None"),
    ECHO("Echo"),
    REWIND("Rewind"),
    TAPE_STOP("Tape stop"),
    FAR_AWAY("Fade to far"),
    REVERB("Reverb wash"),
    FILTER("Filter sweep"),
}
val AutoLoadMoreKey = booleanPreferencesKey("autoLoadMore")
val AutoDownloadOnLikeKey = booleanPreferencesKey("autoDownloadOnLike")
val AutoSkipNextOnErrorKey = booleanPreferencesKey("autoSkipNextOnError")
val PauseOnDeviceMuteKey = booleanPreferencesKey("pauseOnDeviceMute")
val DeviceMutePlaybackRecoveryVolumeKey = intPreferencesKey("deviceMutePlaybackRecoveryVolume")
val AutoStartOnBluetoothKey = booleanPreferencesKey("autoStartOnBluetooth")
val StopMusicOnTaskClearKey = booleanPreferencesKey("stopMusicOnTaskClear")
val WakelockKey = booleanPreferencesKey("wakelock")
val ArtistSeparatorsKey = stringPreferencesKey("artistSeparators")
val ExternalDownloaderEnabledKey = booleanPreferencesKey("externalDownloaderEnabled")
val ExternalDownloaderPackageKey = stringPreferencesKey("externalDownloaderPackage")
val PlaylistTagsFilterKey = stringPreferencesKey("playlistTagsFilter")
val ShowHomeCategoryChipsKey = booleanPreferencesKey("showHomeCategoryChips")
val ShowTagsInLibraryKey = booleanPreferencesKey("showTagsInLibrary")

val EqualizerEnabledKey = booleanPreferencesKey("equalizerEnabled")
val EqualizerBandLevelsMbKey = stringPreferencesKey("equalizerBandLevelsMb")
val EqualizerOutputGainEnabledKey = booleanPreferencesKey("equalizerOutputGainEnabled")
val EqualizerOutputGainMbKey = intPreferencesKey("equalizerOutputGainMb")
val EqualizerBassBoostEnabledKey = booleanPreferencesKey("equalizerBassBoostEnabled")
val EqualizerBassBoostStrengthKey = intPreferencesKey("equalizerBassBoostStrength")
val EqualizerVirtualizerEnabledKey = booleanPreferencesKey("equalizerVirtualizerEnabled")
val EqualizerVirtualizerStrengthKey = intPreferencesKey("equalizerVirtualizerStrength")
val EqualizerSelectedProfileIdKey = stringPreferencesKey("equalizerSelectedProfileId")
val EqualizerCustomProfilesJsonKey = stringPreferencesKey("equalizerCustomProfilesJson")
val AudioLabStateJsonKey = stringPreferencesKey("audioLabStateJson")

val PreferUsbDacKey = booleanPreferencesKey("preferUsbDac")
val UsbPassthroughKey = booleanPreferencesKey("usbDacPassthrough")
val HiResOutputKey = booleanPreferencesKey("hiResFloatOutput")
val HiFiResamplerKey = booleanPreferencesKey("hiFiResampler")
val AudioPassModeKey = stringPreferencesKey("audioPassMode")
val AudioPassFixedVolumeKey = booleanPreferencesKey("audioPassFixedVolume")
val AudioPassRestoreKey = stringPreferencesKey("audioPassRestore")

enum class AudioPassMode(val minSdk: Int) {
    SONG_RATE(34),
    BIT_PERFECT(34),
    DIRECT_USB(24),
    EXCLUSIVE_USB(27),
    EXCLUSIVE_DAC(27),
    ;

    val exclusive: Boolean get() = this != SONG_RATE

    companion object {
        val Default: AudioPassMode
            get() = if (android.os.Build.VERSION.SDK_INT >= 34) SONG_RATE else DIRECT_USB
    }
}

val MaxImageCacheSizeKey = intPreferencesKey("maxImageCacheSize")
val SmartTrimmerKey = booleanPreferencesKey("smartTrimmer")
val MaxSongCacheSizeKey = intPreferencesKey("maxSongCacheSize")
val MaxCanvasCacheSizeKey = intPreferencesKey("maxCanvasCacheSize")
val StorageFolderIdKey = stringPreferencesKey("storageFolderId")
val StorageFolderTreeUriKey = stringPreferencesKey("storageFolderTreeUri")
val StorageFolderPathKey = stringPreferencesKey("storageFolderPath")
val StorageFolderDisplayNameKey = stringPreferencesKey("storageFolderDisplayName")

val PauseListenHistoryKey = booleanPreferencesKey("pauseListenHistory")
val PauseSearchHistoryKey = booleanPreferencesKey("pauseSearchHistory")
val DisableScreenshotKey = booleanPreferencesKey("disableScreenshot")

val DiscordTokenKey = stringPreferencesKey("discordToken")
val DiscordRefreshTokenKey = stringPreferencesKey("discordRefreshToken")
val DiscordTokenExpiresAtKey = longPreferencesKey("discordTokenExpiresAt")
val DiscordInfoDismissedKey = booleanPreferencesKey("discordInfoDismissed")
val DiscordUsernameKey = stringPreferencesKey("discordUsername")
val DiscordNameKey = stringPreferencesKey("discordName")
val DiscordAvatarUrlKey = stringPreferencesKey("discordAvatarUrl")
val EnableDiscordRPCKey = booleanPreferencesKey("discordRPCEnable")

// Discord activity customization keys
val DiscordActivityNameKey = stringPreferencesKey("discordActivityName")
val DiscordActivityDetailsKey = stringPreferencesKey("discordActivityDetails")
val DiscordActivityStateKey = stringPreferencesKey("discordActivityState")

// Custom button labels and urls for Discord activity buttons
val DiscordActivityButton1LabelKey = stringPreferencesKey("discordActivityButton1Label")
val DiscordActivityButton1UrlSourceKey = stringPreferencesKey("discordActivityButton1UrlSource")
val DiscordActivityButton1CustomUrlKey = stringPreferencesKey("discordActivityButton1CustomUrl")
val DiscordActivityButton2LabelKey = stringPreferencesKey("discordActivityButton2Label")
val DiscordActivityButton2UrlSourceKey = stringPreferencesKey("discordActivityButton2UrlSource")
val DiscordActivityButton2CustomUrlKey = stringPreferencesKey("discordActivityButton2CustomUrl")
val DiscordActivityButton1EnabledKey = booleanPreferencesKey("discordActivityButton1Enabled")
val DiscordActivityButton2EnabledKey = booleanPreferencesKey("discordActivityButton2Enabled")
val DiscordShowWhenPausedKey = booleanPreferencesKey("discordShowWhenPaused")

// Activity type for Discord presence (PLAYING, STREAMING, LISTENING, WATCHING, COMPETING)
val DiscordActivityTypeKey = stringPreferencesKey("discordActivityType")
val DiscordPresenceStatusKey = stringPreferencesKey("discordPresenceStatus") // "ONLINE", "IDLE", "DND", "INVISIBLE"

// Discord image selection keys
// Values for type keys: "thumbnail", "artist", "appicon", "custom"
val DiscordLargeImageTypeKey = stringPreferencesKey("discordLargeImageType")
val DiscordLargeTextSourceKey = stringPreferencesKey("discordLargeTextSource")
val DiscordLargeTextCustomKey = stringPreferencesKey("discordLargeTextCustom")
val DiscordLargeImageCustomUrlKey = stringPreferencesKey("discordLargeImageCustomUrl")
val DiscordSmallImageTypeKey = stringPreferencesKey("discordSmallImageType")
val DiscordSmallImageCustomUrlKey = stringPreferencesKey("discordSmallImageCustomUrl")

// Activity platform (discord client platform) selection
val DiscordActivityPlatformKey = stringPreferencesKey("discordActivityPlatform")

val TranslatorContextsKey = stringPreferencesKey("translatorContexts")
val TranslatorTargetLangKey = stringPreferencesKey("translatorTargetLang")
val EnableTranslatorKey = booleanPreferencesKey("enableTranslator")

val ChipSortTypeKey = stringPreferencesKey("chipSortType")
val SongSortTypeKey = stringPreferencesKey("songSortType")
val SongSortDescendingKey = booleanPreferencesKey("songSortDescending")
val PlaylistSongSortTypeKey = stringPreferencesKey("playlistSongSortType")
val PlaylistSongSortDescendingKey = booleanPreferencesKey("playlistSongSortDescending")
val AutoPlaylistSongSortTypeKey = stringPreferencesKey("autoPlaylistSongSortType")
val AutoPlaylistSongSortDescendingKey = booleanPreferencesKey("autoPlaylistSongSortDescending")
val ArtistSortTypeKey = stringPreferencesKey("artistSortType")
val ArtistSortDescendingKey = booleanPreferencesKey("artistSortDescending")
val AlbumSortTypeKey = stringPreferencesKey("albumSortType")
val AlbumSortDescendingKey = booleanPreferencesKey("albumSortDescending")
val PlaylistSortTypeKey = stringPreferencesKey("playlistSortType")
val PlaylistSortDescendingKey = booleanPreferencesKey("playlistSortDescending")
val ArtistSongSortTypeKey = stringPreferencesKey("artistSongSortType")
val ArtistSongSortDescendingKey = booleanPreferencesKey("artistSongSortDescending")
val MixSortTypeKey = stringPreferencesKey("mixSortType")
val MixSortDescendingKey = booleanPreferencesKey("albumSortDescending")

val SongFilterKey = stringPreferencesKey("songFilter")
val ArtistFilterKey = stringPreferencesKey("artistFilter")
val AlbumFilterKey = stringPreferencesKey("albumFilter")

val LastLikeSongSyncKey = longPreferencesKey("last_like_song_sync")
val LastLibSongSyncKey = longPreferencesKey("last_library_song_sync")
val LastAlbumSyncKey = longPreferencesKey("last_album_sync")
val LastArtistSyncKey = longPreferencesKey("last_artist_sync")
val LastPlaylistSyncKey = longPreferencesKey("last_playlist_sync")
val LastSpotifySyncKey = longPreferencesKey("lastSpotifySync")

val ArtistViewTypeKey = stringPreferencesKey("artistViewType")
val AlbumViewTypeKey = stringPreferencesKey("albumViewType")

val QuickPicksKey = stringPreferencesKey("discover")

val NewsLastReadTimestampKey = longPreferencesKey("news_last_read_timestamp")
val SpeedDialSongIdsKey = stringPreferencesKey("speedDialSongIds")
val PreferredLyricsProviderKey = stringPreferencesKey("lyricsProvider")
val LyricsProviderOrderKey = stringPreferencesKey("lyricsProviderOrder")

enum class LibraryViewType {
    LIST,
    GRID,
    ;

    fun toggle() =
        when (this) {
            LIST -> GRID
            GRID -> LIST
        }
}

enum class QuickPicksDisplayMode {
    HERO,
    CARD,
    LIST,
}

val QuickPicksDisplayModeKey = stringPreferencesKey("quickPicksDisplayMode")

enum class SongFilter {
    LIBRARY,
    LIKED,
    DOWNLOADED,
}

enum class ArtistFilter {
    LIBRARY,
    LIKED,
}

enum class AlbumFilter {
    LIBRARY,
    LIKED,
    DOWNLOADED,
    DOWNLOADED_FULL,
}

enum class AutoPlaylistSongSortType {
    CREATE_DATE,
    NAME,
    ARTIST,
    PLAY_TIME,
}

enum class MixSortType {
    CREATE_DATE,
    NAME,
    LAST_UPDATED,
}

enum class GridItemSize {
    BIG,
    SMALL,
}

enum class MyTopFilter {
    ALL_TIME,
    DAY,
    WEEK,
    MONTH,
    YEAR,
    ;

    fun toTimeMillis(): Long =
        when (this) {
            DAY -> {
                LocalDateTime
                    .now()
                    .minusDays(1)
                    .toInstant(ZoneOffset.UTC)
                    .toEpochMilli()
            }

            WEEK -> {
                LocalDateTime
                    .now()
                    .minusWeeks(1)
                    .toInstant(ZoneOffset.UTC)
                    .toEpochMilli()
            }

            MONTH -> {
                LocalDateTime
                    .now()
                    .minusMonths(1)
                    .toInstant(ZoneOffset.UTC)
                    .toEpochMilli()
            }

            YEAR -> {
                LocalDateTime
                    .now()
                    .minusMonths(12)
                    .toInstant(ZoneOffset.UTC)
                    .toEpochMilli()
            }

            ALL_TIME -> {
                0
            }
        }
}

enum class QuickPicks {
    QUICK_PICKS,
    LAST_LISTEN,
    DONT_SHOW,
}

enum class PreferredLyricsProvider {
    BETTER_LYRICS,
    YOULY_PLUS,
    LRCLIB,
    KUGOU,
    SIMPMUSIC,
    UNISON,
}

val DefaultLyricsProviderOrder =
    listOf(
        PreferredLyricsProvider.BETTER_LYRICS,
        PreferredLyricsProvider.YOULY_PLUS,
        PreferredLyricsProvider.LRCLIB,
        PreferredLyricsProvider.KUGOU,
        PreferredLyricsProvider.SIMPMUSIC,
        PreferredLyricsProvider.UNISON,
    )

fun deserializeLyricsProviderOrder(orderStr: String?): List<PreferredLyricsProvider> {
    if (orderStr.isNullOrBlank()) return DefaultLyricsProviderOrder

    val parsed =
        orderStr
            .split(",")
            .mapNotNull { name ->
                PreferredLyricsProvider.entries.find { it.name == name.trim() }
            }.distinct()

    val normalized =
        when {
            parsed.take(3) ==
                listOf(
                    PreferredLyricsProvider.LRCLIB,
                    PreferredLyricsProvider.KUGOU,
                    PreferredLyricsProvider.BETTER_LYRICS,
                )
            -> listOf(PreferredLyricsProvider.BETTER_LYRICS) + parsed.filterNot { it == PreferredLyricsProvider.BETTER_LYRICS }

            else -> parsed
        }

    val missing = DefaultLyricsProviderOrder.filterNot { it in normalized }
    return normalized + missing
}

enum class PlayerButtonsStyle {
    DEFAULT,
    SECONDARY,
}

enum class PlayerDesignStyle {
    V1,
    V2,
    V3,
    V4,
    V5,
    V6,
    V7,
    V8,
    V9,
}

enum class PlayerBackgroundStyle {
    DEFAULT,
    GRADIENT,
    CUSTOM,
    BLUR,
    COLORING,
    BLUR_GRADIENT,
    GLOW,
    GLOW_ANIMATED,
}

enum class MiniPlayerBackgroundStyle {
    THEME,
    GRADIENT,
    GLOW,
}

enum class HomeBackgroundStyle {
    OFF,
    TONAL,
    CIRCLES,
    RINGS,
    MESH,
    GRID,
    PARTICLES,
    SNOW,
    SPACE,
    LAVA,
    AURORA,
    SAKURA,
    STARRY_METEOR,
    SMOKE_NEBULA,
    OCEAN_RIPPLE,
    AUTUMN_LEAVES,
    ZYX_SNOW,
    ZYX_STARRY,
    ZYX_COFFEE,
    RAIN_NEON,
}

// Noctyra feature preference keys & enums
enum class NoctyraVisualizerType {
    DISABLED,
    M3E_GEOMETRY,
    M3E_AND_FANCY,
    FANCY,
    CIRCULAR,
    STACKED,
    FULL,
    ONESIDE,
    DOUBLESIDE,
    DOUBLESIDE_CIRCULAR,
    ANALOG_WAVE,
}

val PlayerVisualizerTypeKey = stringPreferencesKey("noctyra_player_visualizer_type_v3")
val SeekBarVisualizerEnabledKey = booleanPreferencesKey("noctyra_seekbar_visualizer_enabled")

enum class FullPlayerDeckStyle(val label: String, val subtitle: String, val family: String = "Core") {
    AUTO_THEME("Auto (Ikuti Tema)", "Otomatis menyesuaikan ChordPlay×Melo, Vinyl, ConvX, AudioMix, Liquid Glass, atau Mochy", "Core"),
    CHORDPLAY_MELO_FUSION("ChordPlay × Melo · Full Studio", "Gabungan Haze ChordPlay + kunci gitar Play-Along + Auris Sing + scrubber Melo", "ChordPlay×Melo"),
    CHORDPLAY_JACKET_VINYL("Vinyl · Sleeve Slide-Out LP", "Sampul jaket album terbuka dengan piringan hitam 33⅓ keluar setengah (ChordPlay)", "Vinyl LP"),
    TECHNICS_SL1200_CLUB("Vinyl · Technics SL-1200 DJ", "Turntable klub direct-drive, strobo merah, jarum J-arm, 33/45/78 RPM & scratch", "Vinyl LP"),
    WALNUT_TUBE_VINYL("Vinyl · Walnut & Tube Hi-Fi", "Plinth kayu kenari hangat, tonearm kuningan & cahaya tabung vakum 300B", "Vinyl LP"),
    CRYSTAL_ACRYLIC_VINYL("Vinyl · Crystal Clear Wax", "Piringan hitam akrilik transparan berwarna dengan bias kaca cair", "Vinyl LP"),
    GOLD_MASTER_VINYL("Vinyl · 24K Gold Master", "Cetakan master berlapis emas 24K dengan telemetri PCM Lossless", "Vinyl LP"),
    CYBER_LASER_VINYL("Vinyl · Cyber Optical Laser", "Piringan hitam neon futuristik dengan lengan pembaca laser optik", "Vinyl LP"),
    LIQUID_GLASS_MUSIC("Liquid Glass Music", "iOS 26 Apple Music lens kaca bias, sampul mengambang & kapsul kristal", "Liquid Glass"),
    MELO_STUDIO("Melo · Full Studio", "1:1 Melo mesh 4-blob kabur, SF Pro, scrubber swell iOS & kapsul monokrom", "Melo"),
    NOCTYRA_DEFAULT("Noctyra · Glass Classic", "Kartu sampul kaca klasik + lirik baris langsung", "Core"),
    FLACORE_TURNTABLE("FlaCore · Vinyl Turntable", "Piringan hitam LP berputar, jarum tonearm & dok neumorfik", "Vinyl LP"),
    BITCHORD_STUDIO("BitChord · Hi-Res VU Meter", "Jarum analog dB ganda, jalur sinyal 24-bit & waveform presisi", "Audiophile"),
    LEVYRA_EXPRESSIVE("Levyra · M3 Expressive", "Halo sampul bernapas, pil tersambung & scrubber gelombang", "Levyra"),
    LEVYRA_NOCTURNE_78("Levyra · Nocturne 78 Brass", "Ruang dengar 78-RPM hangat, busur kuningan & tipografi serif", "Vinyl LP"),
    MOCHY_FLAGSHIP("Mochy · Flagship", "Kartu sampul melayang, scrubber berombak & kontrol optik", "Mochy"),
    MOCHY_IPOD("Mochy · iPod Classic", "Bodi aluminium, layar LCD mengilap & Click-Wheel putar", "Mochy"),
    MOCHY_POSTER("Mochy · Full-Bleed Poster", "Poster sampul layar penuh, vinyet sinema & tipografi raksasa", "Mochy"),
    MOCHY_TIMELINE("Mochy · Vertical Timeline", "Garis waktu vertikal di tepi layar, timecode hidup & tata asimetris", "Mochy"),
    MOCHY_LYRICS_STAGE("Mochy · Lyrics Stage", "Panggung lirik karaoke utama dengan header sampul mengambang", "Mochy"),
    MOCHY_BEDSIDE("Mochy · Bedside Clock", "Mode meja tidur OLED tenang dengan jam digital besar & redup lembut", "Mochy"),
    MOCHY_BEDSIDE_TILES("Mochy · Bedside Bento Tiles", "Ubin bento terpisah: jam, sampul, lirik aktif & tombol taktil besar", "Mochy"),
    MOCHY_TERMINAL("Mochy · CRT Terminal", "Layar CRT fosfor garis pindai, spektrum ASCII & tombol [PLAY]", "Mochy"),
    MOCHY_PAPER("Mochy · Editorial Paper", "Lembar majalah cetak krem hangat, garis tipis & cap tinta", "Mochy"),
    MOCHY_OUTLINE("Mochy · CAD Wireframe", "Geometri garis rangka 1dp murni, penanda sudut & kontrol vektor", "Mochy"),
    MOCHY_MIXIT("Mochy · MixIt DJ Booth", "Dek DJ klub dengan indikator BPM, cincin jog-wheel & pad lampu", "Mochy"),
    ZYX_LIQUID_GLASS("ZYX · Specular Liquid Glass", "Kaca kristal bias pelangi, pil melayang & bola progres cair", "ZYX & Glass"),
    ZYX_NEO_POP("ZYX · Brutalist Neo-Pop", "Garis tinta tebal 3dp, bayangan keras 6dp & blok warna pop", "ZYX & Glass"),
    VALEN_ORBIT("Valen · Orbital Halo 360°", "Sampul bundar melayang dengan cincin scrubber orbit 360°", "ZYX & Glass"),
    RETRO_CASSETTE("Archive · Walkman Cassette", "Pita kaset C-90 berjendela dengan dua kumparan berputar nyata", "Retro"),
}

val FullPlayerDeckStyleKey = stringPreferencesKey("noctyra_full_player_deck_style")

enum class MiniPlayerDesignStyle {
    AUTO_THEME,
    CHORDPLAY_MELO_FUSION,
    VINYL_TURNTABLE_DOCK,
    LIQUID_GLASS,
    MELO_BAR,
    MOCHY_FLAGSHIP,
    FLACORE_NEUMORPHIC,
    LEVYRA_EXPRESSIVE,
    LEVYRA_CONNECTED,
    NOCTYRA_CAPSULE,
    MOCHY_IPOD,
    MOCHY_AMBER,
    MOCHY_MIXIT,
    MOCHY_BEDSIDE,
    MOCHY_PAPER,
    VALEN_GLASS,
    MOCHY_OUTLINE,
    MOCHY_BUBBLE,
    MOCHY_TERMINAL,
    AETHER_LIQUID,
    NZIK_DOCK,
    AURIS_SLIM,
    NOMATUNE_PALETTE,
    COMPACT_GLASS,
    CLASSIC,
}

val HideAiMusicEnabledKey = booleanPreferencesKey("noctyra_hide_ai_music_enabled")
val ArtistSignatureWatermarkKey = booleanPreferencesKey("noctyra_artist_signature_watermark")
val PlayAlongInlineEnabledKey = booleanPreferencesKey("noctyra_play_along_inline_enabled")
val PlayAlongLeftHandedKey = booleanPreferencesKey("noctyra_play_along_left_handed")
val PlayAlongCapoFretKey = intPreferencesKey("noctyra_play_along_capo_fret")
val PlayAlongInstrumentKey = stringPreferencesKey("noctyra_play_along_instrument")

enum class LiquidGlassTintMode {
    AUTO_SONG,
    CRYSTAL_CLEAR,
    ICE_CYAN,
    SAKURA_PINK,
    EMERALD_MINT,
}

enum class MeloSurfaceMode {
    GLASS,
    FROST,
    SOLID,
}

val MiniPlayerDesignStyleKey = stringPreferencesKey("noctyra_mini_player_design_style")
val MiniPlayerFollowThemeKey = booleanPreferencesKey("noctyra_mini_player_follow_theme")
val MiniPlayerSyncedLyricsKey = booleanPreferencesKey("noctyra_mini_player_synced_lyrics")

// Per-style contextual Mini-Player tuning keys
val LiquidGlassRefractionKey = floatPreferencesKey("noctyra_liquid_glass_refraction")
val LiquidGlassFrostBlurKey = floatPreferencesKey("noctyra_liquid_glass_frost_blur")
val LiquidGlassRimGlowKey = floatPreferencesKey("noctyra_liquid_glass_rim_glow")
val LiquidGlassTintModeKey = stringPreferencesKey("noctyra_liquid_glass_tint_mode")
val MeloSurfaceModeKey = stringPreferencesKey("noctyra_melo_surface_mode")
val MeloGlassTintKey = stringPreferencesKey("noctyra_melo_glass_tint")
val MeloScrubberStyleKey = stringPreferencesKey("noctyra_melo_scrubber_style")
val MeloDotMatrixHeaderKey = booleanPreferencesKey("noctyra_melo_dot_matrix_header")
val FloatingLyricsShowInAppKey = booleanPreferencesKey("noctyra_floating_lyrics_show_in_app")
val MochyNodeGraphJsonKey = stringPreferencesKey("noctyra_mochy_node_graph_json")
val MochyPairedDevicesJsonKey = stringPreferencesKey("noctyra_mochy_paired_devices_json")
val Mochy3DTiltEnabledKey = booleanPreferencesKey("noctyra_mochy_3d_tilt")
val MochyCoverWashIntensityKey = floatPreferencesKey("noctyra_mochy_cover_wash")
val ValenOrbitRimEnabledKey = booleanPreferencesKey("noctyra_valen_orbit_rim")

// Installable Modules & SimpMusic DJ Mix Studio keys
val InstalledModulesJsonKey = stringPreferencesKey("noctyra_installed_modules_json")
val ActiveSkinModuleIdKey = stringPreferencesKey("noctyra_active_skin_module_id")
val ActiveDspModuleIdKey = stringPreferencesKey("noctyra_active_dsp_module_id")
val DjMixTempoSpeedKey = floatPreferencesKey("noctyra_djmix_tempo_speed")
val DjMixPitchFactorKey = floatPreferencesKey("noctyra_djmix_pitch_factor")
val DjMixAutoFilterKey = booleanPreferencesKey("noctyra_djmix_auto_filter")

val NowPlayingAmbientSceneKey = stringPreferencesKey("noctyra_now_playing_ambient_scene")

enum class CrossfadeCurveType {
    EQUAL_POWER,
    SIMPMUSIC_DJ_FILTER,
    AURIS_FRONT_SWEEP,
    AURIS_BASS_HANDOFF,
    AURIS_ECHO_RIDE,
    AURIS_VOCAL_SEPARATION,
    BITCHORD_STAGED,
    S_CURVE,
    EXPONENTIAL,
    LINEAR,
}

val CrossfadeCurveTypeKey = stringPreferencesKey("noctyra_crossfade_curve_type")
val CrossfadeDjFilterSweepKey = booleanPreferencesKey("noctyra_crossfade_dj_filter_sweep")
val CrossfadeBpmMatchKey = booleanPreferencesKey("noctyra_crossfade_bpm_match")
val CrossfadeEchoOutKey = booleanPreferencesKey("noctyra_crossfade_echo_out")
val CrossfadeVocalSeparationKey = booleanPreferencesKey("noctyra_crossfade_vocal_separation")
val CrossfadeSkipSameAlbumKey = booleanPreferencesKey("noctyra_crossfade_skip_same_album")
val AurisAutomixEngineV2Key = booleanPreferencesKey("noctyra_auris_automix_engine_v2")
val SleepTimerSmoothFadeKey = booleanPreferencesKey("noctyra_sleep_timer_smooth_fade")

val AuraCoverEnabledKey = booleanPreferencesKey("noctyra_aura_cover_enabled")
val AuraCoverIntensityKey = floatPreferencesKey("noctyra_aura_cover_intensity")
val AuraWaveformRingEnabledKey = booleanPreferencesKey("noctyra_aura_waveform_ring_enabled")

val MusicVideoModeEnabledKey = booleanPreferencesKey("noctyra_music_video_mode_enabled")
val MusicVideoMaxHeightKey = intPreferencesKey("noctyra_music_video_max_height")
val MusicVideoUseOwnAudioKey = booleanPreferencesKey("noctyra_music_video_use_own_audio")

enum class LyricsAnimationMode {
    LIQUID_GLASS,
    MELO,
    AETHER,
    VALEN,
    NETHER_FLOW,
    STANDARD,
}

enum class LiquidGlassLyricsStyle(val label: String) {
    CRYSTAL_LENS("Crystal Lens"),
    AURORA_PRISM("Aurora Prism"),
    DEEP_FROST("Deep Frost"),
    MINIMAL_GLOW("Minimal Glow"),
}

val LiquidGlassLyricsStyleKey = stringPreferencesKey("noctyra_liquid_glass_lyrics_style")

enum class MeloLyricsPreset(val label: String) {
    MESH_GLOW("Mesh Glow"),
    PURE_OLED("Pure OLED"),
    DOTO_ACCENT("Doto Accent"),
}

val MeloLyricsPresetKey = stringPreferencesKey("noctyra_melo_lyrics_preset")

enum class ValenScribbleIntensity {
    OFF,
    SUBTLE,
    EXPRESSIVE,
    WILD,
}

val ValenScribbleIntensityKey = stringPreferencesKey("noctyra_valen_scribble_intensity")
val ValenDepthBlurKey = booleanPreferencesKey("noctyra_valen_depth_blur")

enum class FloatingLyricsStyle {
    MOCHY_BUBBLE,
    CINEMA_GLASS,
}

val FloatingLyricsEnabledKey = booleanPreferencesKey("noctyra_floating_lyrics_enabled")
val FloatingLyricsStyleKey = stringPreferencesKey("noctyra_floating_lyrics_style")
val FloatingLyricsInAppOverlayKey = booleanPreferencesKey("noctyra_floating_lyrics_in_app_overlay")
val FloatingLyricsPillCollapsedKey = booleanPreferencesKey("noctyra_floating_lyrics_pill_collapsed")
val FloatingLyricsTouchLockKey = booleanPreferencesKey("noctyra_floating_lyrics_touch_lock")
val FloatingLyricsFontScaleKey = floatPreferencesKey("noctyra_floating_lyrics_font_scale")
val FloatingLyricsPosXKey = intPreferencesKey("noctyra_floating_lyrics_pos_x")
val FloatingLyricsPosYKey = intPreferencesKey("noctyra_floating_lyrics_pos_y")

enum class AetherSubMode {
    CONSTELLATIONS,
    VERSE,
    CONTINUOUS_LINE,
    VINYL,
}

val AetherSubModeKey = stringPreferencesKey("noctyra_aether_sub_mode")
val AetherShowRomanisedKey = booleanPreferencesKey("noctyra_aether_show_romanised")

enum class NetherFlowSubEffect(val label: String, val is3DShape: Boolean = false) {
    FLOW("Flow"),
    CLASSIC("Editorial"),
    POP("Kinetic"),
    LENS("Lens"),
    WALL("Poster"),
    TOWER("Tower"),
    DRIFT("Drift"),
    WAVE("Wave"),
    FISHEYE("Fisheye"),
    FISHEYE_EMOJI("Fisheye Emoji"),
    EMOJI_STACK("Emoji Stack"),
    SHATTER("Shatter"),
    TUNNEL("Tunnel"),
    CUBE("Cube"),
    RIBBON("Ribbon", is3DShape = true),
    ORBIT("Orbit", is3DShape = true),
    SPIRAL("Spiral", is3DShape = true),
    HELIX("Helix", is3DShape = true),
    CYLINDER("Cylinder", is3DShape = true),
    GLOBE("Globe", is3DShape = true),
    FIREWORKS("Fireworks", is3DShape = true),
    SWARM("Swarm", is3DShape = true),
    BLACK_HOLE("Black Hole", is3DShape = true),
    DNA("DNA", is3DShape = true),
    TORNADO("Tornado", is3DShape = true),
    KNOT("Knot", is3DShape = true),
    MOBIUS("Möbius", is3DShape = true),
    ATOM("Atom", is3DShape = true),
    NEON_SWEEP("Neon Sweep"),
    WAVE_BOB("Wave Bob"),
    SHATTER_SHARDS("Shatter Shards"),
}

val LyricsAnimationModeKey = stringPreferencesKey("noctyra_lyrics_animation_mode")
val NetherFlowSubEffectKey = stringPreferencesKey("noctyra_netherflow_sub_effect_v3")
val NetherFlowMoodKey = stringPreferencesKey("noctyra_netherflow_mood")
val NetherFlowFontPairKey = stringPreferencesKey("noctyra_netherflow_font_pair_v3")
val NetherFlowEdgeStyleKey = stringPreferencesKey("noctyra_netherflow_edge_style")
val NetherFlowBackdropKey = stringPreferencesKey("noctyra_netherflow_backdrop")
val NetherFlowVocalGlowKey = floatPreferencesKey("noctyra_netherflow_vocal_glow")

// Keys for customized background
val PlayerCustomImageUriKey = stringPreferencesKey("playerCustomImageUri")
val PlayerCustomBlurKey = floatPreferencesKey("playerCustomBlur")
val PlayerCustomContrastKey = floatPreferencesKey("playerCustomContrast")
val PlayerCustomBrightnessKey = floatPreferencesKey("playerCustomBrightness")

val LyricsAnimationStyleKey = stringPreferencesKey("lyricsAnimationStyle")

enum class LyricsAnimationStyle {
    NONE,
    FADE,
    GLOW,
    SLIDE,
    KARAOKE,
    APPLE,
}

val LyricsTextSizeKey = floatPreferencesKey("lyricsTextSize")
val LyricsLineSpacingKey = floatPreferencesKey("lyricsLineSpacing")
val LyricsLineBlurKey = booleanPreferencesKey("lyricsLineBlur")

val TopSize = stringPreferencesKey("topSize")

val HISTORY_DURATION_LEGACY_FLOAT_KEY = floatPreferencesKey("historyDuration")
val HistoryDuration = intPreferencesKey("historyDuration")

val PlayerButtonsStyleKey = stringPreferencesKey("player_buttons_style")
val PlayerBackgroundStyleKey = stringPreferencesKey("playerBackgroundStyle")
val ShowLyricsKey = booleanPreferencesKey("showLyrics")
val ShowLyricsPlayerControlsKey = booleanPreferencesKey("showLyricsPlayerControls")
val ShowLyricsRomanizationKey = booleanPreferencesKey("showLyricsRomanization")
val ShowLyricsTranslationKey = booleanPreferencesKey("showLyricsTranslation")
val LyricsTextPositionKey = stringPreferencesKey("lyricsTextPosition")
val LyricsClickKey = booleanPreferencesKey("lyricsClick")
val LyricsScrollKey = booleanPreferencesKey("lyricsScrollKey")
val LyricsRomanizeJapaneseKey = booleanPreferencesKey("lyricsRomanizeJapanese")
val LyricsRomanizeKoreanKey = booleanPreferencesKey("lyricsRomanizeKorean")
val LyricsRomanizeChineseKey = booleanPreferencesKey("lyricsRomanizeChinese")
val LyricsRomanizeHindiKey = booleanPreferencesKey("lyricsRomanizeHindi")
val LyricsRomanizeOtherLanguagesKey = booleanPreferencesKey("lyricsRomanizeOtherLanguages")
val TranslateLyricsKey = booleanPreferencesKey("translateLyrics")

// Queue lyrics pre-load settings
val PreloadQueueLyricsEnabledKey = booleanPreferencesKey("preload_queue_lyrics_enabled")
val QueueLyricsPreloadCountKey = intPreferencesKey("queue_lyrics_preload_count")

val PlayerVolumeKey = floatPreferencesKey("playerVolume")
val RepeatModeKey = intPreferencesKey("repeatMode")

val SearchSourceKey = stringPreferencesKey("searchSource")
val SwipeThumbnailKey = booleanPreferencesKey("swipeThumbnail")
val SwipeSensitivityKey = floatPreferencesKey("swipeSensitivity")

enum class SearchSource {
    LOCAL,
    ONLINE,
    ;

    fun toggle() =
        when (this) {
            LOCAL -> ONLINE
            ONLINE -> LOCAL
        }
}

val VisitorDataKey = stringPreferencesKey("visitorData")
val DataSyncIdKey = stringPreferencesKey("dataSyncId")
val InnerTubeCookieKey = stringPreferencesKey("innerTubeCookie")
val PoTokenKey = stringPreferencesKey("poToken")
val AccountNameKey = stringPreferencesKey("accountName")
val AccountEmailKey = stringPreferencesKey("accountEmail")
val AccountChannelHandleKey = stringPreferencesKey("accountChannelHandle")
val SavedAccountsKey = stringPreferencesKey("savedAccounts")
val UseLoginForBrowse = booleanPreferencesKey("useLoginForBrowse")
val SpotifySpDcKey = stringPreferencesKey("spotify_sp_dc")
val SpotifySpKeyKey = stringPreferencesKey("spotify_sp_key")
val SpotifyAccessTokenKey = stringPreferencesKey("spotify_access_token")
val SpotifyAccessTokenExpiresAtKey = longPreferencesKey("spotify_access_token_expires_at")
val SpotifyAccountNameKey = stringPreferencesKey("spotify_account_name")
val SpotifyAccountAvatarUrlKey = stringPreferencesKey("spotify_account_avatar_url")
val ShowSpotifyPlaylistsKey = booleanPreferencesKey("show_spotify_playlists")
val EnableSpotifyKey = ShowSpotifyPlaylistsKey
val UseSpotifyHomeKey = booleanPreferencesKey("use_spotify_home")
val SpotifyLibraryPlaylistsCacheKey = stringPreferencesKey("spotify_library_playlists_cache")
val SpotifyLikedSongsCacheKey = stringPreferencesKey("spotify_liked_songs_cache")
val SpotifyProfileRecentItemsKey = stringPreferencesKey("spotify_profile_recent_items_json")
val SpotifyProfileTopTracksKey = stringPreferencesKey("spotify_profile_top_tracks_json")
val SpotifyProfileArtistsKey = stringPreferencesKey("spotify_profile_artists_json")
val SpotifyProfileCacheTsKey = longPreferencesKey("spotify_profile_cache_ts")
val UseSpotifySearchKey = booleanPreferencesKey("use_spotify_search")
val SpotifySyncLikesKey = booleanPreferencesKey("spotify_sync_likes")
val HideYtmLikedSongsKey = booleanPreferencesKey("hide_ytm_liked_songs")
val EnableLosslessKey = booleanPreferencesKey("enable_lossless")
val EnableMonochromeKey = booleanPreferencesKey("enable_monochrome")
val EnableQobuzKey = booleanPreferencesKey("enable_qobuz")
val MonochromeServersKey = stringPreferencesKey("monochrome_servers")
val LosslessProviderOrderKey = stringPreferencesKey("lossless_provider_order")
val MemoryCacheToggleKey = booleanPreferencesKey("memory_cache_toggle")
val DownloadLocationUriKey = stringPreferencesKey("download_location_uri")
val QobuzAppIdKey = stringPreferencesKey("qobuz_app_id")
val QobuzAppSecretKey = stringPreferencesKey("qobuz_app_secret")
val QobuzUserAuthTokenKey = stringPreferencesKey("qobuz_user_auth_token")

val WebClientPoTokenEnabledKey = booleanPreferencesKey("webClientPoTokenEnabled")
val PoTokenGvsKey = stringPreferencesKey("poTokenGvs")
val PoTokenPlayerKey = stringPreferencesKey("poTokenPlayer")
val UseVisitorDataKey = booleanPreferencesKey("useVisitorData")
val PoTokenSourceUrlKey = stringPreferencesKey("poTokenSourceUrl")

val LanguageCodeToName =
    mapOf(
        "en" to "English (US)",
        "en-GB" to "English (UK)",
        "en-NG" to "English (Nigeria)",
        "ja" to "日本語",
        "ko" to "한국어",
        "vi" to "Tiếng Việt",
        "zh" to "中文",
        "zh-CN" to "简体中文",
        "zh-TW" to "繁體中文",
        "fr" to "Français",
        "de" to "Deutsch",
        "es" to "Español",
        "pt" to "Português",
        "pt-BR" to "Português (Brasil)",
        "ru" to "Русский",
        "it" to "Italiano",
        "nl" to "Nederlands",
        "pl" to "Polski",
        "tr" to "Türkçe",
        "ar" to "العربية",
        "hi" to "हिन्दी",
        "th" to "ไทย",
        "id" to "Bahasa Indonesia",
        "ms" to "Bahasa Melayu",
        "uk" to "Українська",
        "cs" to "Čeština",
        "el" to "Ελληνικά",
        "he" to "עברית",
        "hu" to "Magyar",
        "ro" to "Română",
        "fi" to "Suomi",
        "da" to "Dansk",
        "no" to "Norsk",
        "sv" to "Svenska",
        "sk" to "Slovenčina",
        "bg" to "Български",
        "hr" to "Hrvatski",
        "sr" to "Српски",
        "lt" to "Lietuvių",
        "lv" to "Latviešu",
        "et" to "Eesti",
    )

// Languages that ship a values-*/strings.xml in app/src/main/res. The in-app UI language
// picker is limited to these; LanguageCodeToName stays complete for YouTube content locale.
val LanguageCodesWithUiResources =
    setOf(
        "en", "en-GB", "en-NG",
        "ja", "ko", "vi",
        "zh", "zh-CN", "zh-TW",
        "fr", "de", "es",
        "pt", "pt-BR", "ru",
        "it", "nl", "pl",
        "tr", "ar", "hi", "th",
        "id", "ms", "uk",
        "he", "ro", "sk", "et",
    )

val CountryCodeToName =
    mapOf(
        "JP" to "Japan",
        "KR" to "South Korea",
        "US" to "United States",
        "GB" to "United Kingdom",
        "CN" to "China",
        "TW" to "Taiwan",
        "HK" to "Hong Kong",
        "FR" to "France",
        "DE" to "Germany",
        "ES" to "Spain",
        "MX" to "Mexico",
        "BR" to "Brazil",
        "RU" to "Russia",
        "IT" to "Italy",
        "NL" to "Netherlands",
        "PL" to "Poland",
        "TR" to "Turkey",
        "AU" to "Australia",
        "CA" to "Canada",
        "IN" to "India",
        "ID" to "Indonesia",
        "TH" to "Thailand",
        "VN" to "Vietnam",
        "NG" to "Nigeria",
        "PH" to "Philippines",
        "MY" to "Malaysia",
        "SG" to "Singapore",
        "AR" to "Argentina",
        "CL" to "Chile",
        "CO" to "Colombia",
        "PE" to "Peru",
        "ZA" to "South Africa",
        "EG" to "Egypt",
        "SA" to "Saudi Arabia",
        "AE" to "United Arab Emirates",
    )

// App rating / star prompt preferences
val LaunchCountKey = intPreferencesKey("launch_count")
val OnboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
val HasPressedStarKey = booleanPreferencesKey("has_pressed_star")
val RemindAfterKey = intPreferencesKey("remind_after")

// Update settings
val EnableUpdateNotificationKey = booleanPreferencesKey("enableUpdateNotification")
val UpdateChannelKey = stringPreferencesKey("updateChannel")
val LastUpdateCheckKey = longPreferencesKey("lastUpdateCheck")
val LastNotifiedVersionKey = stringPreferencesKey("lastNotifiedVersion")

val GitHubContributorsEtagKey = stringPreferencesKey("github_contributors_etag")
val GitHubContributorsJsonKey = stringPreferencesKey("github_contributors_json")
val GitHubContributorsLastCheckedAtKey = longPreferencesKey("github_contributors_last_checked_at")
val GitHubTranslationContributorsJsonKey = stringPreferencesKey("github_translation_contributors_json")
val GitHubTranslationContributorsLastCheckedAtKey = longPreferencesKey("github_translation_contributors_last_checked_at")

val GitHubReleasesEtagKey = stringPreferencesKey("github_releases_etag")
val GitHubReleasesJsonKey = stringPreferencesKey("github_releases_json")
val GitHubReleasesLastCheckedAtKey = longPreferencesKey("github_releases_last_checked_at")
val GitHubReleasesFingerprintKey = stringPreferencesKey("github_releases_fingerprint")
val DismissedUpdateVersionKey = stringPreferencesKey("dismissed_update_version")

val TogetherOnlineEndpointCacheKey = stringPreferencesKey("together_online_endpoint_cache")
val TogetherOnlineEndpointLastCheckedAtKey = longPreferencesKey("together_online_endpoint_last_checked_at")

enum class UpdateChannel {
    STABLE,
    NIGHTLY,
    DAILY_NIGHTLY,
}

val SponsorBlockEnabledKey = booleanPreferencesKey("sponsorBlockEnabled")
val SponsorBlockCategoriesKey = stringSetPreferencesKey("sponsorBlockCategories")
val SponsorBlockApiUrlKey = stringPreferencesKey("sponsorBlockApiUrl")

val AddonRepositoriesKey = stringPreferencesKey("addonRepositories")

/**
 * Selectable Live Ambient Animations behind Lyrics View (works across ALL 6 Lyrics Engines).
 */
enum class LyricsBackgroundAnimation(val label: String) {
    AUTO_ENGINE("Default Engine"),
    NZIK_M3E_SPECTRUM("✦ N-Zik M3E + Spectrum"),
    NZIK_HALO_WAVE("◉ N-Zik Wave + Halo"),
    AURORA_RIBBONS("🌌 Aurora Borealis"),
    STARRY_METEOR("☄ Meteor & Bintang"),
    GALACTIC_NEBULA("🪐 Galactic Nebula"),
    SAKURA_PETALS("🌸 Kelopak Sakura"),
    RAIN_NEON("🌧 Hujan Neon"),
    FIREFLIES("✨ Kunang-Kunang"),
    OCEAN_RIPPLES("🌊 Riak Samudra"),
    CRYSTAL_SNOW("❄ Salju Kristal"),
    LIQUID_LAVA("🔥 Liquid Lava"),
    VELVET_SMOKE("💨 Velvet Smoke"),
    PRISM_CAUSTICS("💎 Prism Caustics"),
}

val LyricsBackgroundAnimationKey = stringPreferencesKey("noctyra_lyrics_bg_animation_v1")

/**
 * Fused Liquid Glass × HyperIsland (1812z) × One UI Dynamic Island (sampple-korea) × BitChord preferences.
 */
enum class BitChordDynamicIslandMode(val label: String) {
    IN_APP("Di Dalam Aplikasi"),
    SYSTEM_WIDE("Luar & Dalam Aplikasi (Bebas Geser)"),
    OFF("Nonaktif"),
}

enum class BitChordDynamicIslandStyle(val label: String) {
    HYPER_SPLIT_GLASS("🫧 HyperIsland Split"),
    ONEUI_FROST_GLOW("✦ One UI Liquid Glow"),
    LYRICS_AND_WAVE("💎 Liquid Dual-Wing"),
    WIDE_KARAOKE("🎤 Karaoke Kristal"),
    WAVE_COMPACT("◉ Mini Vinyl + Wave"),
}

enum class DynamicIslandGlassTint(val label: String, val swatchHex: Long) {
    ICE_CYAN("🩵 Ice Cyan", 0xFF5CE1FF),
    SAKURA_ROSE("🌸 Sakura Rose", 0xFFFF7EB6),
    AURORA_VIOLET("💜 Aurora Violet", 0xFFB388FF),
    EMERALD_MINT("💚 Emerald Mint", 0xFF4ADE80),
    AMBER_GOLD("🧡 Amber Gold", 0xFFFFB74D),
    CRYSTAL_CLEAR("💎 Crystal Clear", 0xFFE6F4FF),
    AUTO_COVER("🎨 Warna Sampul", 0xFF7CE8FF),
    CUSTOM_HUE("🌈 Warna Bebas", 0xFFFF6EC7),
}

val BitChordDynamicIslandModeKey = stringPreferencesKey("bitchord_dynamic_island_mode_v1")
val BitChordDynamicIslandStyleKey = stringPreferencesKey("bitchord_dynamic_island_style_v2")
val DynamicIslandGlassTintKey = stringPreferencesKey("dynamic_island_glass_tint_v1")
val DynamicIslandCustomHueKey = floatPreferencesKey("dynamic_island_custom_hue_v1")
val DynamicIslandPosXKey = intPreferencesKey("dynamic_island_pos_x_v1")
val DynamicIslandPosYKey = intPreferencesKey("dynamic_island_pos_y_v1")
val BitChordDynamicIslandKaraokeKey = booleanPreferencesKey("bitchord_dynamic_island_karaoke_v1")
val BitChordDynamicIslandVinylSpinKey = booleanPreferencesKey("bitchord_dynamic_island_vinyl_spin_v1")

