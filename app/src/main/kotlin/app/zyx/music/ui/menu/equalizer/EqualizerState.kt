/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.menu.equalizer

import androidx.compose.runtime.Composable
import app.zyx.music.constants.EqualizerBandLevelsMbKey
import app.zyx.music.constants.EqualizerBassBoostEnabledKey
import app.zyx.music.constants.EqualizerBassBoostStrengthKey
import app.zyx.music.constants.EqualizerCustomProfilesJsonKey
import app.zyx.music.constants.EqualizerEnabledKey
import app.zyx.music.constants.EqualizerOutputGainEnabledKey
import app.zyx.music.constants.EqualizerOutputGainMbKey
import app.zyx.music.constants.EqualizerSelectedProfileIdKey
import app.zyx.music.constants.EqualizerVirtualizerEnabledKey
import app.zyx.music.constants.EqualizerVirtualizerStrengthKey
import app.zyx.music.playback.EqProfile
import app.zyx.music.playback.EqProfilesPayload
import app.zyx.music.utils.rememberPreference

internal class EqualizerState(
    val eqEnabled: Boolean,
    val setEqEnabled: (Boolean) -> Unit,
    val selectedProfileId: String,
    val setSelectedProfileId: (String) -> Unit,
    val bandLevelsRaw: String,
    val setBandLevelsRaw: (String) -> Unit,
    val outputGainEnabled: Boolean,
    val setOutputGainEnabled: (Boolean) -> Unit,
    val outputGainMb: Int,
    val setOutputGainMb: (Int) -> Unit,
    val bassBoostEnabled: Boolean,
    val setBassBoostEnabled: (Boolean) -> Unit,
    val bassBoostStrength: Int,
    val setBassBoostStrength: (Int) -> Unit,
    val virtualizerEnabled: Boolean,
    val setVirtualizerEnabled: (Boolean) -> Unit,
    val virtualizerStrength: Int,
    val setVirtualizerStrength: (Int) -> Unit,
    val customProfilesJson: String,
    val setCustomProfilesJson: (String) -> Unit,
)

@Composable
internal fun rememberEqualizerState(): EqualizerState {
    val (eqEnabled, setEqEnabled) = rememberPreference(EqualizerEnabledKey, defaultValue = false)
    val (selectedProfileId, setSelectedProfileId) = rememberPreference(EqualizerSelectedProfileIdKey, defaultValue = "flat")
    val (bandLevelsRaw, setBandLevelsRaw) = rememberPreference(EqualizerBandLevelsMbKey, defaultValue = "")
    val (outputGainEnabled, setOutputGainEnabled) = rememberPreference(EqualizerOutputGainEnabledKey, defaultValue = false)
    val (outputGainMb, setOutputGainMb) = rememberPreference(EqualizerOutputGainMbKey, defaultValue = 0)
    val (bassBoostEnabled, setBassBoostEnabled) = rememberPreference(EqualizerBassBoostEnabledKey, defaultValue = false)
    val (bassBoostStrength, setBassBoostStrength) = rememberPreference(EqualizerBassBoostStrengthKey, defaultValue = 0)
    val (virtualizerEnabled, setVirtualizerEnabled) = rememberPreference(EqualizerVirtualizerEnabledKey, defaultValue = false)
    val (virtualizerStrength, setVirtualizerStrength) = rememberPreference(EqualizerVirtualizerStrengthKey, defaultValue = 0)
    val (customProfilesJson, setCustomProfilesJson) = rememberPreference(EqualizerCustomProfilesJsonKey, defaultValue = "")

    return EqualizerState(
        eqEnabled = eqEnabled,
        setEqEnabled = setEqEnabled,
        selectedProfileId = selectedProfileId,
        setSelectedProfileId = setSelectedProfileId,
        bandLevelsRaw = bandLevelsRaw,
        setBandLevelsRaw = setBandLevelsRaw,
        outputGainEnabled = outputGainEnabled,
        setOutputGainEnabled = setOutputGainEnabled,
        outputGainMb = outputGainMb,
        setOutputGainMb = setOutputGainMb,
        bassBoostEnabled = bassBoostEnabled,
        setBassBoostEnabled = setBassBoostEnabled,
        bassBoostStrength = bassBoostStrength,
        setBassBoostStrength = setBassBoostStrength,
        virtualizerEnabled = virtualizerEnabled,
        setVirtualizerEnabled = setVirtualizerEnabled,
        virtualizerStrength = virtualizerStrength,
        setVirtualizerStrength = setVirtualizerStrength,
        customProfilesJson = customProfilesJson,
        setCustomProfilesJson = setCustomProfilesJson,
    )
}

internal fun applyProfileToEqualizer(
    state: EqualizerState,
    profile: EqProfile,
    updatedPayload: EqProfilesPayload? = null,
) {
    state.setEqEnabled(true)
    state.setBandLevelsRaw(encodeBandLevelsMb(profile.bandLevelsMb))
    state.setOutputGainMb(profile.outputGainMb)
    state.setOutputGainEnabled(profile.outputGainMb != 0)
    state.setBassBoostStrength(profile.bassBoostStrength)
    state.setBassBoostEnabled(profile.bassBoostStrength != 0)
    state.setVirtualizerStrength(profile.virtualizerStrength)
    state.setVirtualizerEnabled(profile.virtualizerStrength != 0)
    if (updatedPayload != null) {
        state.setCustomProfilesJson(encodeProfilesPayload(updatedPayload))
    }
    state.setSelectedProfileId("profile:${profile.id}")
}

internal fun resolveProfileTitleAndSubtitle(
    selectedProfileId: String,
    systemPresets: List<String>?,
    profiles: List<EqProfile>,
    flatString: String,
    manualString: String,
    customProfileString: String,
    systemPresetString: String,
    profileHintString: String,
): Pair<String, String> {
    val activeProfileId = selectedProfileId.removePrefix("profile:").takeIf { selectedProfileId.startsWith("profile:") }
    val activeProfile = profiles.firstOrNull { it.id == activeProfileId }
    val selectedSystemPresetName =
        selectedProfileId
            .removePrefix("system:")
            .toIntOrNull()
            ?.let { index -> systemPresets?.getOrNull(index) }

    val title =
        when {
            selectedProfileId == "flat" -> flatString
            selectedSystemPresetName != null -> selectedSystemPresetName
            activeProfile != null -> activeProfile.name
            else -> manualString
        }

    val subtitle =
        when {
            activeProfile != null -> customProfileString
            selectedSystemPresetName != null -> systemPresetString
            else -> profileHintString
        }

    return title to subtitle
}
