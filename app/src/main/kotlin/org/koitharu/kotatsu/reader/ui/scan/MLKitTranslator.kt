// Adapted from Tachiyomi AT's MLKitTranslator (Apache-2.0). See docs/sumber-kode.md.
package org.koitharu.kotatsu.reader.ui.scan

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

internal class ModelPreparationException(cause: Exception) : Exception(cause)

internal class MLKitTranslator(private val fromLang: ScanLanguage) : AutoCloseable {
    private var translator: Translator? = null
    private var prepared = false
    private val cache = object : LinkedHashMap<String, String>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?) = size > 256
    }

    private fun getTranslatorClient(): Translator {
        if (translator == null) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(fromLang.code)
                .setTargetLanguage(TranslateLanguage.INDONESIAN)
                .build()
            translator = Translation.getClient(options)
        }
        return checkNotNull(translator)
    }

    suspend fun prepare() {
        if (prepared) return
        try {
            getTranslatorClient().downloadModelIfNeeded(DownloadConditions.Builder().build()).await()
            prepared = true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw ModelPreparationException(e)
        }
    }

    suspend fun translate(block: TranslationBlock): String {
        // Translate the whole bubble for context, rather than each OCR line independently.
        val text = block.text.replace(Regex("\\s+"), " ").trim()
        return cache[text] ?: getTranslatorClient().translate(text).await().ifBlank { text }.also { cache[text] = it }
    }

    override fun close() {
        translator?.close()
        translator = null
        prepared = false
    }
}
