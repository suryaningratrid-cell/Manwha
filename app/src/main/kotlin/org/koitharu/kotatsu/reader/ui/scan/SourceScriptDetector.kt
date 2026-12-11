package org.koitharu.kotatsu.reader.ui.scan

/** The recognizer has already selected one script model; score evidence for that model, not OCR volume alone. */
internal fun scriptEvidence(languageTag: String, samples: Iterable<String>): Int {
	var hangul = 0
	var kana = 0
	var han = 0
	var latin = 0
	for (sample in samples) {
		for (code in sample.codePoints().toArray()) {
			when (Character.UnicodeScript.of(code)) {
				Character.UnicodeScript.HANGUL -> hangul++
				Character.UnicodeScript.HIRAGANA, Character.UnicodeScript.KATAKANA -> kana++
				Character.UnicodeScript.HAN -> han++
				Character.UnicodeScript.LATIN -> latin++
				else -> Unit
			}
		}
	}
	return when (languageTag) {
		"ko" -> if (hangul >= 3) hangul.coerceAtMost(40) * 12 else 0
		"ja" -> if (kana >= 2) kana.coerceAtMost(40) * 10 + han.coerceAtMost(kana) * 2 else 0
		"zh" -> if (han >= 3) han.coerceAtMost(30) * 4 else 0
		"en" -> if (latin >= 4) latin.coerceAtMost(45) else 0
		else -> 0
	}
}
