package app.zyx.music.ui.screens.settings

import app.zyx.music.constants.AppFontPreference

sealed interface SettingsUiEvent {
    data class SelectAccentColor(val colorHex: String) : SettingsUiEvent
    data class SelectFont(val preference: AppFontPreference) : SettingsUiEvent
    object DismissError : SettingsUiEvent
}
