/*
 * ZYX Music Player (2026)
 * ZYX preference keys. Kept in the ZYX module so all new features can be toggled without
 * touching Yuma's own key list; the app reads them with rememberPreference like any other key.
 */

package app.zyx.music.zyx.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/* ---- Ambient background ---- */
val ZyxAmbientStyleKey = stringPreferencesKey("zyx.ambient.style")
val ZyxAmbientReactivityKey = stringPreferencesKey("zyx.ambient.reactivity")
val ZyxAmbientIntensityKey = floatPreferencesKey("zyx.ambient.intensity")
val ZyxAmbientSpeedKey = floatPreferencesKey("zyx.ambient.speed")
val ZyxAmbientFollowArtworkKey = booleanPreferencesKey("zyx.ambient.followArtwork")
val ZyxAmbientOnPlayerKey = booleanPreferencesKey("zyx.ambient.onPlayer")
val ZyxAmbientOnHomeKey = booleanPreferencesKey("zyx.ambient.onHome")

/* ---- Animated lyrics ---- */
val ZyxLyricsAnimationKey = stringPreferencesKey("zyx.lyrics.animation")
val ZyxLyricsTimingModeKey = stringPreferencesKey("zyx.lyrics.timing")
val ZyxLyricsAnimatedEnabledKey = booleanPreferencesKey("zyx.lyrics.animated")
val ZyxLyricsFontSizeKey = floatPreferencesKey("zyx.lyrics.fontSize")
val ZyxLyricsAccentKey = stringPreferencesKey("zyx.lyrics.accentHex")

/* ---- Visualizer ---- */
val ZyxVisualizerStyleKey = stringPreferencesKey("zyx.visualizer.style")
val ZyxVisualizerOnPlayerKey = booleanPreferencesKey("zyx.visualizer.onPlayer")
val ZyxVisualizerBarsKey = floatPreferencesKey("zyx.visualizer.bars")
val ZyxVisualizerSensitivityKey = floatPreferencesKey("zyx.visualizer.sensitivity")

/* ---- Theme studio ---- */
val ZyxThemePackKey = stringPreferencesKey("zyx.theme.pack")
val ZyxThemeAccentOverrideKey = stringPreferencesKey("zyx.theme.accentOverride")

/* ---- Aura ---- */
val ZyxAuraEnabledKey = booleanPreferencesKey("zyx.aura.enabled")
val ZyxAuraIntensityKey = floatPreferencesKey("zyx.aura.intensity")
val ZyxAuraPulseKey = booleanPreferencesKey("zyx.aura.pulse")
val ZyxAuraThemeLinkedKey = booleanPreferencesKey("zyx.aura.themeLinked")

/* ---- Mini player ---- */
val ZyxMiniPlayerEnabledKey = booleanPreferencesKey("zyx.miniPlayer.enabled")
val ZyxMiniPlayerStyleKey = stringPreferencesKey("zyx.miniPlayer.style")
val ZyxMiniPlayerSwipeSkipKey = booleanPreferencesKey("zyx.miniPlayer.swipeSkip")

/* ---- Visualizer flavours (Nzik / SpatialFlow) ---- */
val ZyxNzikEnabledKey = booleanPreferencesKey("zyx.visualizer.nzik")
val ZyxNzikStyleKey = stringPreferencesKey("zyx.visualizer.nzikStyle")
val ZyxSpatialVisualizerEnabledKey = booleanPreferencesKey("zyx.visualizer.spatialFlow")

/* ---- Wrapped ---- */
val ZyxWrappedEnabledKey = booleanPreferencesKey("zyx.wrapped.enabled")
val ZyxWrappedStyleKey = stringPreferencesKey("zyx.wrapped.style")
val ZyxWrappedLastSeenYearKey = stringPreferencesKey("zyx.wrapped.lastSeenYear")

/* ---- Video ---- */
val ZyxVideoEnabledKey = booleanPreferencesKey("zyx.video.enabled")
val ZyxVideoAudioFocusDuckKey = booleanPreferencesKey("zyx.video.duckAudio")

/* ---- Sync / spatial ---- */
val ZyxSpatialWayvKey = booleanPreferencesKey("zyx.spatial.wayv")
val ZyxSpatialWayvStrengthKey = floatPreferencesKey("zyx.spatial.wayvStrength")
