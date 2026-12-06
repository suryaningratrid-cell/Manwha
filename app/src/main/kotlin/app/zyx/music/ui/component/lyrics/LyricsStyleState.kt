/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.ui.component.lyrics

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.zyx.music.constants.LyricsClickKey
import app.zyx.music.constants.LyricsLineBlurKey
import app.zyx.music.constants.LyricsLineSpacingKey
import app.zyx.music.constants.LyricsRomanizeChineseKey
import app.zyx.music.constants.LyricsRomanizeHindiKey
import app.zyx.music.constants.LyricsRomanizeJapaneseKey
import app.zyx.music.constants.LyricsRomanizeKoreanKey
import app.zyx.music.constants.LyricsRomanizeOtherLanguagesKey
import app.zyx.music.constants.LyricsScrollKey
import app.zyx.music.constants.LyricsTextSizeKey
import app.zyx.music.constants.PlayerBackgroundStyle
import app.zyx.music.constants.PlayerBackgroundStyleKey
import app.zyx.music.constants.ShowLyricsRomanizationKey
import app.zyx.music.constants.ShowLyricsTranslationKey
import app.zyx.music.lyrics.language.LyricsRomanizationPreferences
import app.zyx.music.ui.theme.rememberArchiveTuneLyricsFontFamily
import app.zyx.music.utils.rememberEnumPreference
import app.zyx.music.utils.rememberPreference

@Stable
internal class LyricsStyleState(
    val lyricsClick: Boolean,
    val lyricsScroll: Boolean,
    val lyricsTextSize: Float,
    val lyricsLineSpacing: Float,
    val lyricsLineBlur: Boolean,
    val showLyricsRomanization: Boolean,
    val showLyricsTranslation: Boolean,
    val lyricsFontFamily: FontFamily?,
    val romanizationPreferences: LyricsRomanizationPreferences,
    val textColor: Color,
    val normalTextStyle: TextStyle,
)

@Composable
internal fun rememberLyricsStyleState(
    textColorOverride: Color?,
    lyricsLineBlurOverride: Boolean?,
): LyricsStyleState {
    val (lyricsClick) = rememberPreference(LyricsClickKey, defaultValue = true)
    val (lyricsScroll) = rememberPreference(LyricsScrollKey, defaultValue = true)
    val (lyricsTextSize) = rememberPreference(LyricsTextSizeKey, defaultValue = 26f)
    val (lyricsLineSpacing) = rememberPreference(LyricsLineSpacingKey, defaultValue = 1.3f)
    val (lyricsLineBlurPreference) = rememberPreference(LyricsLineBlurKey, defaultValue = true)
    val (showLyricsRomanization) = rememberPreference(ShowLyricsRomanizationKey, defaultValue = true)
    val (showLyricsTranslation) = rememberPreference(ShowLyricsTranslationKey, defaultValue = true)
    val (romanizeChinese) = rememberPreference(LyricsRomanizeChineseKey, defaultValue = true)
    val (romanizeHindi) = rememberPreference(LyricsRomanizeHindiKey, defaultValue = true)
    val (romanizeJapanese) = rememberPreference(LyricsRomanizeJapaneseKey, defaultValue = true)
    val (romanizeKorean) = rememberPreference(LyricsRomanizeKoreanKey, defaultValue = true)
    val (romanizeOtherLanguages) = rememberPreference(LyricsRomanizeOtherLanguagesKey, defaultValue = true)

    val romanizationPreferences =
        remember(
            romanizeJapanese,
            romanizeKorean,
            romanizeChinese,
            romanizeHindi,
            romanizeOtherLanguages,
        ) {
            LyricsRomanizationPreferences(
                romanizeJapanese = romanizeJapanese,
                romanizeKorean = romanizeKorean,
                romanizeChinese = romanizeChinese,
                romanizeHindi = romanizeHindi,
                romanizeOther = romanizeOtherLanguages,
            )
        }

    val lyricsFontFamily = rememberArchiveTuneLyricsFontFamily()
    val playerBackground by rememberEnumPreference(PlayerBackgroundStyleKey, PlayerBackgroundStyle.DEFAULT)
    val textColor =
        textColorOverride ?: if (playerBackground == PlayerBackgroundStyle.DEFAULT) {
            MaterialTheme.colorScheme.onBackground
        } else {
            Color.White
        }
    val lyricsLineBlur = lyricsLineBlurOverride ?: lyricsLineBlurPreference

    val typography = MaterialTheme.typography
    val normalTextStyle =
        remember(lyricsTextSize, lyricsLineSpacing, lyricsFontFamily, typography) {
            typography.headlineMedium.copy(
                fontSize = lyricsTextSize.sp,
                lineHeight = (lyricsTextSize * lyricsLineSpacing).sp,
                fontWeight = FontWeight.Bold,
                fontFamily = lyricsFontFamily,
            )
        }
    return remember(
        lyricsClick,
        lyricsScroll,
        lyricsTextSize,
        lyricsLineSpacing,
        lyricsLineBlur,
        showLyricsRomanization,
        showLyricsTranslation,
        lyricsFontFamily,
        romanizationPreferences,
        textColor,
        normalTextStyle,
    ) {
        LyricsStyleState(
            lyricsClick = lyricsClick,
            lyricsScroll = lyricsScroll,
            lyricsTextSize = lyricsTextSize,
            lyricsLineSpacing = lyricsLineSpacing,
            lyricsLineBlur = lyricsLineBlur,
            showLyricsRomanization = showLyricsRomanization,
            showLyricsTranslation = showLyricsTranslation,
            lyricsFontFamily = lyricsFontFamily,
            romanizationPreferences = romanizationPreferences,
            textColor = textColor,
            normalTextStyle = normalTextStyle,
        )
    }
}
