/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package app.zyx.music.lossless

import android.content.Context
import app.zyx.music.constants.EnableMonochromeKey
import app.zyx.music.constants.LosslessProviderOrderKey
import app.zyx.music.constants.MonochromeServersKey
import app.zyx.music.flaccore.monochrome.MonochromeConfig
import app.zyx.music.utils.dataStore
import app.zyx.music.utils.getAsync

class MonochromeConfigImpl(private val context: Context) : MonochromeConfig {
    override suspend fun monochromeEnabled(): Boolean {
        return context.dataStore.getAsync(EnableMonochromeKey, true)
    }

    override suspend fun customServers(): List<String> {
        val raw = context.dataStore.getAsync(MonochromeServersKey, "")
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    override suspend fun providerOrder(): List<String> {
        val raw = context.dataStore.getAsync(LosslessProviderOrderKey, "monochrome,qbdlx")
        if (raw.isBlank()) return listOf("monochrome", "qbdlx")
        return raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}
