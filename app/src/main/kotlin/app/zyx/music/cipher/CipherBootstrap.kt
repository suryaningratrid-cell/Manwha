/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */
package app.zyx.music.cipher

import android.content.Context
import android.util.Log
import app.zyx.music.BuildConfig
import app.zyx.music.innertube.YouTube
import app.zyx.music.obfuscator.MoriCipherConfig
import app.zyx.music.obfuscator.MoriCipherRuntime
import app.zyx.music.obfuscator.MoriPlayerScriptProvider
import app.zyx.music.obfuscator.MoriRhinoCipherAdapter
import app.zyx.music.obfuscator.quickjs.QuickJsCipher
import app.zyx.music.obfuscator.quickjs.QuickJsCipherAdapter
import app.zyx.music.obfuscator.quickjs.asQuickJsProvider
import java.io.File

object CipherBootstrap {
    private var initialized = false

    @Synchronized
    fun init(
        context: Context,
        defaultEngine: CipherEngineType = CipherEngineType.RHINO,
    ) {
        if (initialized) {
            CipherBridge.selectEngine(defaultEngine)
            return
        }

        CipherTrace.sink = if (BuildConfig.DEBUG) {
            { message -> Log.d("CipherTrace", message) }
        } else {
            null
        }

        val appContext = context.applicationContext
        val cacheDir = File(appContext.noBackupFilesDir, "mori_cipher")

        CipherBridge.registerFactory(CipherEngineType.RHINO) {
            MoriCipherRuntime.initialize(
                MoriCipherConfig(
                    cacheDirectory = cacheDir,
                    proxyProvider = { YouTube.streamProxy },
                ),
            )
            MoriRhinoCipherAdapter()
        }

        CipherBridge.registerFactory(CipherEngineType.QUICKJS) {
            val provider = MoriPlayerScriptProvider(
                cacheDirectory = cacheDir,
                proxyProvider = { YouTube.streamProxy },
            )
            val cipher = QuickJsCipher(
                context = appContext,
                playerScriptProvider = provider.asQuickJsProvider(),
            )
            QuickJsCipherAdapter(cipher)
        }

        CipherBridge.selectEngine(defaultEngine)
        initialized = true
    }
}
