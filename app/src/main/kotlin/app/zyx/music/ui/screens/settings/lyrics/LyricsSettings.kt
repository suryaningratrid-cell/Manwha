/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package app.zyx.music.ui.screens.settings

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import app.zyx.music.ui.screens.settings.components.YumaSettingsScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import app.zyx.music.LocalPlayerAwareWindowInsets
import app.zyx.music.R
import app.zyx.music.constants.EnableBetterLyricsKey
import app.zyx.music.constants.EnableKugouKey
import app.zyx.music.constants.EnableLrcLibKey
import app.zyx.music.constants.EnableSimpMusicLyricsKey
import app.zyx.music.constants.EnableUnisonLyricsKey
import app.zyx.music.constants.EnableYouLyPlusLyricsKey
import app.zyx.music.constants.LyricsClickKey
import app.zyx.music.constants.LyricsLineBlurKey
import app.zyx.music.constants.LyricsLineSpacingKey
import app.zyx.music.constants.LyricsProviderOrderKey
import app.zyx.music.constants.LyricsRomanizeChineseKey
import app.zyx.music.constants.LyricsRomanizeHindiKey
import app.zyx.music.constants.LyricsRomanizeJapaneseKey
import app.zyx.music.constants.LyricsRomanizeKoreanKey
import app.zyx.music.constants.LyricsRomanizeOtherLanguagesKey
import app.zyx.music.constants.LyricsScrollKey
import app.zyx.music.constants.LyricsTextSizeKey
import app.zyx.music.constants.PreloadQueueLyricsEnabledKey
import app.zyx.music.constants.QueueLyricsPreloadCountKey
import app.zyx.music.constants.deserializeLyricsProviderOrder
import app.zyx.music.ui.component.IconButton
import app.zyx.music.ui.settings.SettingsDimensions
import app.zyx.music.ui.utils.backToMain
import app.zyx.music.utils.rememberPreference
import app.zyx.music.ui.screens.settings.ContentSettingsViewModel

@Composable
fun LyricsSettings(
    navController: NavController,
    viewModel: ContentSettingsViewModel = hiltViewModel(),
) {
    var showClearLyricsDialog by remember { mutableStateOf(false) }
    var showProviderOrderDialog by rememberSaveable { mutableStateOf(false) }
    var showLyricsTextSizeDialog by rememberSaveable { mutableStateOf(false) }
    var showLyricsLineSpacingDialog by rememberSaveable { mutableStateOf(false) }

    val (lyricsClick, onLyricsClickChange) = rememberPreference(LyricsClickKey, defaultValue = true)
    val (lyricsScroll, onLyricsScrollChange) = rememberPreference(LyricsScrollKey, defaultValue = true)
    val (lyricsTextSize, onLyricsTextSizeChange) =
        rememberPreference(LyricsTextSizeKey, defaultValue = LyricsContract.DEFAULT_TEXT_SIZE)
    val (lyricsLineSpacing, onLyricsLineSpacingChange) =
        rememberPreference(LyricsLineSpacingKey, defaultValue = LyricsContract.DEFAULT_LINE_SPACING)
    val (enableLrclib, onEnableLrclibChange) = rememberPreference(key = EnableLrcLibKey, defaultValue = true)
    val (enableKugou, onEnableKugouChange) = rememberPreference(key = EnableKugouKey, defaultValue = true)
    val (enableBetterLyrics, onEnableBetterLyricsChange) = rememberPreference(key = EnableBetterLyricsKey, defaultValue = true)
    val (enableYouLyPlusLyrics, onEnableYouLyPlusLyricsChange) =
        rememberPreference(key = EnableYouLyPlusLyricsKey, defaultValue = true)
    val (enableSimpMusicLyrics, onEnableSimpMusicLyricsChange) =
        rememberPreference(key = EnableSimpMusicLyricsKey, defaultValue = true)
    val (enableUnisonLyrics, onEnableUnisonLyricsChange) =
        rememberPreference(key = EnableUnisonLyricsKey, defaultValue = true)
    val (providerOrderStr, onProviderOrderStrChange) =
        rememberPreference(
            key = LyricsProviderOrderKey,
            defaultValue = "",
        )
    val providerOrder =
        remember(providerOrderStr) {
            deserializeLyricsProviderOrder(providerOrderStr)
        }
    val (lyricsLineBlur, onLyricsLineBlurChange) = rememberPreference(LyricsLineBlurKey, defaultValue = true)
    val (lyricsRomanizeJapanese, onLyricsRomanizeJapaneseChange) =
        rememberPreference(LyricsRomanizeJapaneseKey, defaultValue = true)
    val (lyricsRomanizeKorean, onLyricsRomanizeKoreanChange) =
        rememberPreference(LyricsRomanizeKoreanKey, defaultValue = true)
    val (lyricsRomanizeChinese, onLyricsRomanizeChineseChange) =
        rememberPreference(LyricsRomanizeChineseKey, defaultValue = true)
    val (lyricsRomanizeHindi, onLyricsRomanizeHindiChange) =
        rememberPreference(LyricsRomanizeHindiKey, defaultValue = true)
    val (lyricsRomanizeOtherLanguages, onLyricsRomanizeOtherLanguagesChange) =
        rememberPreference(
            LyricsRomanizeOtherLanguagesKey,
            defaultValue = true,
        )
    val (preloadQueueLyricsEnabled, onPreloadQueueLyricsEnabledChange) =
        rememberPreference(
            PreloadQueueLyricsEnabledKey,
            defaultValue = true,
        )
    val (queueLyricsPreloadCount, onQueueLyricsPreloadCountChange) =
        rememberPreference(
            QueueLyricsPreloadCountKey,
            defaultValue = LyricsContract.DEFAULT_QUEUE_PRELOAD_COUNT,
        )

    if (showClearLyricsDialog) {
        ClearLyricsDialog(
            onDismiss = { showClearLyricsDialog = false },
            onConfirm = {
                viewModel.clearLyricsCache()
                showClearLyricsDialog = false
            },
        )
    }

    if (showProviderOrderDialog) {
        LyricsProviderOrderDialog(
            initialOrder = providerOrder,
            onDismiss = { showProviderOrderDialog = false },
            onConfirm = { newOrder ->
                onProviderOrderStrChange(newOrder.joinToString(",") { it.name })
                showProviderOrderDialog = false
            },
        )
    }

    if (showLyricsTextSizeDialog) {
        LyricsTextSizeDialog(
            initialTextSize = lyricsTextSize,
            onDismiss = { showLyricsTextSizeDialog = false },
            onConfirm = { newTextSize ->
                onLyricsTextSizeChange(newTextSize)
                showLyricsTextSizeDialog = false
            },
        )
    }

    if (showLyricsLineSpacingDialog) {
        LyricsLineSpacingDialog(
            initialLineSpacing = lyricsLineSpacing,
            onDismiss = { showLyricsLineSpacingDialog = false },
            onConfirm = { newLineSpacing ->
                onLyricsLineSpacingChange(newLineSpacing)
                showLyricsLineSpacingDialog = false
            },
        )
    }

    val state =
        LyricsSettingsUiState(
            lyricsClick = lyricsClick,
            lyricsScroll = lyricsScroll,
            lyricsLineBlur = lyricsLineBlur,
            lyricsTextSize = lyricsTextSize,
            lyricsLineSpacing = lyricsLineSpacing,
            enableBetterLyrics = enableBetterLyrics,
            enableYouLyPlusLyrics = enableYouLyPlusLyrics,
            enableLrclib = enableLrclib,
            enableKugou = enableKugou,
            enableUnisonLyrics = enableUnisonLyrics,
            enableSimpMusicLyrics = enableSimpMusicLyrics,
            providerOrder = providerOrder,
            lyricsRomanizeJapanese = lyricsRomanizeJapanese,
            lyricsRomanizeKorean = lyricsRomanizeKorean,
            lyricsRomanizeChinese = lyricsRomanizeChinese,
            lyricsRomanizeHindi = lyricsRomanizeHindi,
            lyricsRomanizeOtherLanguages = lyricsRomanizeOtherLanguages,
            preloadQueueLyricsEnabled = preloadQueueLyricsEnabled,
            queueLyricsPreloadCount = queueLyricsPreloadCount,
        )

    val actions =
        LyricsSettingsUiActions(
            onNavigateUp = navController::navigateUp,
            onNavigateHome = navController::backToMain,
            onLyricsClickChange = onLyricsClickChange,
            onLyricsScrollChange = onLyricsScrollChange,
            onLyricsLineBlurChange = onLyricsLineBlurChange,
            onLyricsTextSizeChange = onLyricsTextSizeChange,
            onLyricsLineSpacingChange = onLyricsLineSpacingChange,
            onOpenTextSizeDialog = { showLyricsTextSizeDialog = true },
            onOpenLineSpacingDialog = { showLyricsLineSpacingDialog = true },
            onEnableBetterLyricsChange = onEnableBetterLyricsChange,
            onEnableYouLyPlusLyricsChange = onEnableYouLyPlusLyricsChange,
            onEnableLrclibChange = onEnableLrclibChange,
            onEnableKugouChange = onEnableKugouChange,
            onEnableUnisonLyricsChange = onEnableUnisonLyricsChange,
            onEnableSimpMusicLyricsChange = onEnableSimpMusicLyricsChange,
            onOpenProviderOrderDialog = { showProviderOrderDialog = true },
            onLyricsRomanizeJapaneseChange = onLyricsRomanizeJapaneseChange,
            onLyricsRomanizeKoreanChange = onLyricsRomanizeKoreanChange,
            onLyricsRomanizeChineseChange = onLyricsRomanizeChineseChange,
            onLyricsRomanizeHindiChange = onLyricsRomanizeHindiChange,
            onLyricsRomanizeOtherLanguagesChange = onLyricsRomanizeOtherLanguagesChange,
            onPreloadQueueLyricsEnabledChange = onPreloadQueueLyricsEnabledChange,
            onQueueLyricsPreloadCountChange = onQueueLyricsPreloadCountChange,
            onClearLyricsCacheClick = { showClearLyricsDialog = true },
        )

    LyricsSettingsScreen(
        state = state,
        actions = actions,
    )
}

@Composable
internal fun LyricsSettingsScreen(
    state: LyricsSettingsUiState,
    actions: LyricsSettingsUiActions,
    modifier: Modifier = Modifier,
) {
    YumaSettingsScaffold(
        title = { Text(stringResource(R.string.lyrics)) },
        onBackClick = actions.onNavigateUp,
        onBackLongClick = actions.onNavigateHome,
        modifier = modifier,
    ) {
        LyricsSettingsContent(
            state = state,
            actions = actions,
        )
    }
}
