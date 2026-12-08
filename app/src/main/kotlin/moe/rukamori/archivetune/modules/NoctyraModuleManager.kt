/*
 * Noctyra Music v1.8.0 — Installable Modules & Extensions Engine
 * Inspired by `realidkroo/Mochy-Music` (`modules/SkinParser.kt`, `ModuleStoreScreen.kt`)
 * and integrated with Noctyra Theme, Mini-Player, Lyrics Stage, DJ Crossfade, & QuickJS Addons.
 * Licensed under GPL-3.0
 */

package moe.rukamori.archivetune.modules

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import androidx.media3.common.PlaybackParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import moe.rukamori.archivetune.constants.ActiveDspModuleIdKey
import moe.rukamori.archivetune.constants.ActiveSkinModuleIdKey
import moe.rukamori.archivetune.constants.AetherSubMode
import moe.rukamori.archivetune.constants.AetherSubModeKey
import moe.rukamori.archivetune.constants.CrossfadeBpmMatchKey
import moe.rukamori.archivetune.constants.CrossfadeCurveType
import moe.rukamori.archivetune.constants.CrossfadeCurveTypeKey
import moe.rukamori.archivetune.constants.CrossfadeDjFilterSweepKey
import moe.rukamori.archivetune.constants.CrossfadeDurationKey
import moe.rukamori.archivetune.constants.CrossfadeEnabledKey
import moe.rukamori.archivetune.constants.DjMixPitchFactorKey
import moe.rukamori.archivetune.constants.DjMixTempoSpeedKey
import moe.rukamori.archivetune.constants.InstalledModulesJsonKey
import moe.rukamori.archivetune.constants.LiquidGlassFrostBlurKey
import moe.rukamori.archivetune.constants.LiquidGlassRefractionKey
import moe.rukamori.archivetune.constants.LyricsAnimationMode
import moe.rukamori.archivetune.constants.LyricsAnimationModeKey
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyle
import moe.rukamori.archivetune.constants.MiniPlayerDesignStyleKey
import moe.rukamori.archivetune.constants.MiniPlayerFollowThemeKey
import moe.rukamori.archivetune.constants.ValenScribbleIntensity
import moe.rukamori.archivetune.constants.ValenScribbleIntensityKey
import moe.rukamori.archivetune.playback.PlayerConnection
import moe.rukamori.archivetune.ui.theme.NoctyraSkinModuleSpec
import moe.rukamori.archivetune.utils.dataStore
import java.net.HttpURLConnection
import java.net.URL

enum class NoctyraModuleType {
    SKIN,
    DSP_DJ,
    LYRICS_STAGE,
}

@Serializable
data class NoctyraModuleManifest(
    val id: String,
    val name: String,
    val author: String = "Flacore Community",
    val version: String = "1.0.0",
    val description: String = "",
    val type: NoctyraModuleType = NoctyraModuleType.SKIN,
    val enabled: Boolean = true,
    // Skin fields (also supports Mochy `bg`, `surface`, `accent`, `ink`, `border`, `radius` JSON keys!)
    val backgroundHex: String? = null,
    val surfaceHex: String? = null,
    val primaryHex: String? = null,
    val secondaryHex: String? = null,
    val textHex: String? = null,
    val borderHex: String? = null,
    val cornerRadiusDp: Float? = null,
    val forceDark: Boolean? = true,
    val useDotMatrix: Boolean = false,
    val useMonospace: Boolean = false,
    val miniPlayerStyle: String? = null,
    // DSP / DJ Mix fields
    val crossfadeSeconds: Float? = null,
    val crossfadeCurve: String? = null,
    val djFilterSweep: Boolean? = null,
    val bpmMatch: Boolean? = null,
    val playbackSpeed: Float? = null,
    val playbackPitch: Float? = null,
    // Lyrics Stage fields
    val lyricsEngine: String? = null,
    val aetherSubMode: String? = null,
    val valenScribble: String? = null,
)

object NoctyraModuleManager {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    val builtInCatalog: List<NoctyraModuleManifest> = listOf(
        NoctyraModuleManifest(
            id = "skin.ios26.liquid_glass",
            name = "iOS 26 Ultra Liquid Glass",
            author = "Melo × Noctyra Lab",
            version = "1.8.0",
            description = "Mengaktifkan AGSL Clear Liquid Glass Mini-Player dengan pembiasan lensa optik jernih dan aksen biru safir es.",
            type = NoctyraModuleType.SKIN,
            backgroundHex = "#070B14",
            surfaceHex = "#101827",
            primaryHex = "#6CE5FF",
            secondaryHex = "#A5B4FC",
            textHex = "#F8FAFC",
            borderHex = "#336CE5FF",
            cornerRadiusDp = 26f,
            forceDark = true,
            miniPlayerStyle = MiniPlayerDesignStyle.LIQUID_GLASS.name,
        ),
        NoctyraModuleManifest(
            id = "skin.melo.nothing_red",
            name = "Melo × Nothing OS Red Dot",
            author = "aarush-io/melo Port",
            version = "1.8.0",
            description = "Kanvas hitam OLED murni, tipografi matriks titik Doto, garis tepi 0.5dp, aksen merah Nothing OS, & Melo Dot Mini-Player.",
            type = NoctyraModuleType.SKIN,
            backgroundHex = "#000000",
            surfaceHex = "#141416",
            primaryHex = "#FF2838",
            secondaryHex = "#FAFAFA",
            textHex = "#FAFAFA",
            borderHex = "#2E2E32",
            cornerRadiusDp = 14f,
            forceDark = true,
            useDotMatrix = true,
            miniPlayerStyle = MiniPlayerDesignStyle.MELO_BAR.name,
        ),
        NoctyraModuleManifest(
            id = "skin.mochy.cyberdeck",
            name = "Mochy Cyber-Deck 2077",
            author = "Mochy Skin Format",
            version = "1.4.2",
            description = "Skin ala Mochy JSON: sudut tajam brutalist, kuning siber #FCEE0A & sian neon #00F0FF dengan font terminal monospace.",
            type = NoctyraModuleType.SKIN,
            backgroundHex = "#07080D",
            surfaceHex = "#121521",
            primaryHex = "#FCEE0A",
            secondaryHex = "#00F0FF",
            textHex = "#F6F7FB",
            borderHex = "#66FCEE0A",
            cornerRadiusDp = 4f,
            forceDark = true,
            useMonospace = true,
            miniPlayerStyle = MiniPlayerDesignStyle.MOCHY_TERMINAL.name,
        ),
        NoctyraModuleManifest(
            id = "skin.namida.tokyo_neon",
            name = "Namida Midnight Tokyo",
            author = "Namida × SimpMusic",
            version = "2.0.0",
            description = "Palet ungu malam Tokyo #0B0716 dengan aksen magenta elektrik #FF4ECD, sian #3CF2FF, dan kapsul Mochy Bubble.",
            type = NoctyraModuleType.SKIN,
            backgroundHex = "#0B0716",
            surfaceHex = "#17102B",
            primaryHex = "#FF4ECD",
            secondaryHex = "#3CF2FF",
            textHex = "#FDF4FF",
            borderHex = "#44FF4ECD",
            cornerRadiusDp = 24f,
            forceDark = true,
            miniPlayerStyle = MiniPlayerDesignStyle.MOCHY_BUBBLE.name,
        ),
        NoctyraModuleManifest(
            id = "dsp.simpmusic.club_automix",
            name = "SimpMusic Club DJ Automix",
            author = "SimpMusic Audio Lab",
            version = "1.8.0",
            description = "Mengaktifkan transisi DJ 8 detik otomatis dengan kurva SimpMusic Low/High-Pass Filter Sweep & sinkronisasi ketukan BPM.",
            type = NoctyraModuleType.DSP_DJ,
            crossfadeSeconds = 8f,
            crossfadeCurve = CrossfadeCurveType.SIMPMUSIC_DJ_FILTER.name,
            djFilterSweep = true,
            bpmMatch = true,
            playbackSpeed = 1.03f,
            playbackPitch = 1.0f,
        ),
        NoctyraModuleManifest(
            id = "dsp.analog.slowed_dream",
            name = "Midnight Slowed + Analog Tape",
            author = "Noctyra Audio Lab",
            version = "1.2.0",
            description = "Efek tape analog hangat (0.88x tempo & 0.90x pitch) dipadukan dengan crossfade Equal-Power 6 detik yang halus.",
            type = NoctyraModuleType.DSP_DJ,
            crossfadeSeconds = 6f,
            crossfadeCurve = CrossfadeCurveType.EQUAL_POWER.name,
            djFilterSweep = false,
            bpmMatch = false,
            playbackSpeed = 0.88f,
            playbackPitch = 0.90f,
        ),
        NoctyraModuleManifest(
            id = "lyrics.aether.vinyl_stage",
            name = "Aether 33⅓ RPM Vinyl Turntable",
            author = "Aether Stage Pack",
            version = "1.8.0",
            description = "Mengubah panggung lirik ke piringan hitam Aether 33⅓ RPM interaktif yang berputar & bisa digeser jari untuk scrub lirik.",
            type = NoctyraModuleType.LYRICS_STAGE,
            lyricsEngine = LyricsAnimationMode.AETHER.name,
            aetherSubMode = AetherSubMode.VINYL.name,
        ),
        NoctyraModuleManifest(
            id = "lyrics.valen.wild_ink",
            name = "Valen Wild Highlighter Stage",
            author = "Valen Stage Pack",
            version = "1.5.0",
            description = "Mengaktifkan panggung lirik Valen layar penuh dengan coretan tinta ekspresif maksimum (Wild 17-Scribbles).",
            type = NoctyraModuleType.LYRICS_STAGE,
            lyricsEngine = LyricsAnimationMode.VALEN.name,
            valenScribble = ValenScribbleIntensity.WILD.name,
        ),
    )

    fun parseInstalledList(rawJson: String): List<NoctyraModuleManifest> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            json.decodeFromString<List<NoctyraModuleManifest>>(rawJson)
        }.getOrDefault(emptyList())
    }

    fun encodeInstalledList(list: List<NoctyraModuleManifest>): String =
        runCatching { json.encodeToString(list) }.getOrDefault("[]")

    fun exportModuleJson(module: NoctyraModuleManifest): String =
        json.encodeToString(module)

    /**
     * Parses either a native Noctyra `.noctyra.json` manifest OR a Mochy-Music `skin.json` manifest!
     */
    fun parseModuleFromText(rawText: String): Result<NoctyraModuleManifest> = runCatching {
        val trimmed = rawText.trim()
        require(trimmed.startsWith("{")) { "Format modul harus berupa JSON objek {...}" }

        // First try native NoctyraModuleManifest
        val direct = runCatching { json.decodeFromString<NoctyraModuleManifest>(trimmed) }.getOrNull()
        if (direct != null && direct.id.isNotBlank() && direct.name.isNotBlank()) {
            return@runCatching direct
        }

        // Fallback: support Mochy-Music skin JSON keys (`name`, `bg`, `surface`, `accent`, `ink`, `border`, `radius`)
        val obj = json.parseToJsonElement(trimmed).jsonObject
        val name = obj["name"]?.jsonPrimitive?.content ?: "Custom Mochy Skin"
        val id = obj["id"]?.jsonPrimitive?.content
            ?: "custom.${name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"
        NoctyraModuleManifest(
            id = id,
            name = name,
            author = obj["author"]?.jsonPrimitive?.content ?: "Custom JSON",
            version = obj["version"]?.jsonPrimitive?.content ?: "1.0.0",
            description = obj["description"]?.jsonPrimitive?.content ?: "Modul kustom yang dipasang dari JSON",
            type = NoctyraModuleType.SKIN,
            backgroundHex = obj["backgroundHex"]?.jsonPrimitive?.content ?: obj["bg"]?.jsonPrimitive?.content,
            surfaceHex = obj["surfaceHex"]?.jsonPrimitive?.content ?: obj["surface"]?.jsonPrimitive?.content,
            primaryHex = obj["primaryHex"]?.jsonPrimitive?.content ?: obj["accent"]?.jsonPrimitive?.content,
            secondaryHex = obj["secondaryHex"]?.jsonPrimitive?.content ?: obj["accent2"]?.jsonPrimitive?.content,
            textHex = obj["textHex"]?.jsonPrimitive?.content ?: obj["ink"]?.jsonPrimitive?.content,
            borderHex = obj["borderHex"]?.jsonPrimitive?.content ?: obj["border"]?.jsonPrimitive?.content,
            cornerRadiusDp = obj["cornerRadiusDp"]?.jsonPrimitive?.content?.toFloatOrNull()
                ?: obj["radius"]?.jsonPrimitive?.content?.toFloatOrNull(),
        )
    }

    suspend fun fetchModuleFromUrl(url: String): Result<NoctyraModuleManifest> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(url.trim()).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("User-Agent", "NoctyraMusic/1.8.0")
            }
            try {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                parseModuleFromText(body).getOrThrow()
            } finally {
                conn.disconnect()
            }
        }
    }

    fun parseHexColor(hex: String?): Color? {
        if (hex.isNullOrBlank()) return null
        return runCatching {
            Color(android.graphics.Color.parseColor(hex.trim()))
        }.getOrNull()
    }

    fun toSkinSpec(manifest: NoctyraModuleManifest?): NoctyraSkinModuleSpec? {
        if (manifest == null || manifest.type != NoctyraModuleType.SKIN || !manifest.enabled) return null
        return NoctyraSkinModuleSpec(
            id = manifest.id,
            name = manifest.name,
            background = parseHexColor(manifest.backgroundHex),
            surface = parseHexColor(manifest.surfaceHex),
            primary = parseHexColor(manifest.primaryHex),
            secondary = parseHexColor(manifest.secondaryHex),
            textPrimary = parseHexColor(manifest.textHex),
            border = parseHexColor(manifest.borderHex),
            cornerRadiusDp = manifest.cornerRadiusDp,
            forceDark = manifest.forceDark,
            useDotMatrix = manifest.useDotMatrix,
            useMonospace = manifest.useMonospace,
        )
    }

    suspend fun installAndActivate(
        context: Context,
        manifest: NoctyraModuleManifest,
        playerConnection: PlayerConnection?,
    ) {
        context.dataStore.edit { prefs ->
            val existing = parseInstalledList(prefs[InstalledModulesJsonKey].orEmpty()).toMutableList()
            val idx = existing.indexOfFirst { it.id == manifest.id }
            val updated = manifest.copy(enabled = true)
            if (idx >= 0) existing[idx] = updated else existing.add(0, updated)
            prefs[InstalledModulesJsonKey] = encodeInstalledList(existing)

            when (manifest.type) {
                NoctyraModuleType.SKIN -> {
                    prefs[ActiveSkinModuleIdKey] = manifest.id
                    manifest.miniPlayerStyle?.let { styleName ->
                        MiniPlayerDesignStyle.entries.find { it.name == styleName }?.let { style ->
                            prefs[MiniPlayerFollowThemeKey] = false
                            prefs[MiniPlayerDesignStyleKey] = style.name
                            if (style == MiniPlayerDesignStyle.LIQUID_GLASS) {
                                prefs[LiquidGlassRefractionKey] = 0.85f
                                prefs[LiquidGlassFrostBlurKey] = 5f
                            }
                        }
                    }
                }
                NoctyraModuleType.DSP_DJ -> {
                    prefs[ActiveDspModuleIdKey] = manifest.id
                    manifest.crossfadeSeconds?.let { sec ->
                        prefs[CrossfadeEnabledKey] = sec > 0f
                        prefs[CrossfadeDurationKey] = sec
                    }
                    manifest.crossfadeCurve?.let { prefs[CrossfadeCurveTypeKey] = it }
                    manifest.djFilterSweep?.let { prefs[CrossfadeDjFilterSweepKey] = it }
                    manifest.bpmMatch?.let { prefs[CrossfadeBpmMatchKey] = it }
                    manifest.playbackSpeed?.let { prefs[DjMixTempoSpeedKey] = it }
                    manifest.playbackPitch?.let { prefs[DjMixPitchFactorKey] = it }
                }
                NoctyraModuleType.LYRICS_STAGE -> {
                    manifest.lyricsEngine?.let { prefs[LyricsAnimationModeKey] = it }
                    manifest.aetherSubMode?.let { prefs[AetherSubModeKey] = it }
                    manifest.valenScribble?.let { prefs[ValenScribbleIntensityKey] = it }
                }
            }
        }

        if (manifest.type == NoctyraModuleType.DSP_DJ) {
            val spd = (manifest.playbackSpeed ?: 1f).coerceIn(0.5f, 2f)
            val pit = (manifest.playbackPitch ?: 1f).coerceIn(0.5f, 2f)
            playerConnection?.player?.playbackParameters = PlaybackParameters(spd, pit)
        }
    }

    suspend fun setModuleActive(
        context: Context,
        module: NoctyraModuleManifest,
        active: Boolean,
        playerConnection: PlayerConnection?,
    ) {
        if (active) {
            installAndActivate(context, module, playerConnection)
            return
        }
        context.dataStore.edit { prefs ->
            if (prefs[ActiveSkinModuleIdKey] == module.id) {
                prefs[ActiveSkinModuleIdKey] = ""
                prefs[MiniPlayerFollowThemeKey] = true
                prefs[MiniPlayerDesignStyleKey] = MiniPlayerDesignStyle.AUTO_THEME.name
            }
            if (prefs[ActiveDspModuleIdKey] == module.id) {
                prefs[ActiveDspModuleIdKey] = ""
                prefs[DjMixTempoSpeedKey] = 1f
                prefs[DjMixPitchFactorKey] = 1f
            }
        }
        if (module.type == NoctyraModuleType.DSP_DJ) {
            playerConnection?.player?.playbackParameters = PlaybackParameters(1f, 1f)
        }
    }

    suspend fun uninstallModule(
        context: Context,
        moduleId: String,
        playerConnection: PlayerConnection?,
    ) {
        context.dataStore.edit { prefs ->
            val list = parseInstalledList(prefs[InstalledModulesJsonKey].orEmpty())
                .filterNot { it.id == moduleId }
            prefs[InstalledModulesJsonKey] = encodeInstalledList(list)
            if (prefs[ActiveSkinModuleIdKey] == moduleId) {
                prefs[ActiveSkinModuleIdKey] = ""
                prefs[MiniPlayerFollowThemeKey] = true
            }
            if (prefs[ActiveDspModuleIdKey] == moduleId) {
                prefs[ActiveDspModuleIdKey] = ""
                playerConnection?.player?.playbackParameters = PlaybackParameters(1f, 1f)
            }
        }
    }
}
