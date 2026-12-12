package org.koitharu.kotatsu.widget.continuereading

// Adapted from Moon Reader's ContinueReadingWidget.slotCount (MIT).
// Copyright (c) 2026 Varun Fatehpuria and contributors. See licenses/MoonReader-MIT.
internal const val MOON_MAX_SLOTS = 4

internal fun moonWidgetSlotCount(widthDp: Int, heightDp: Int): Int {
	val coverHeight = (heightDp - 16 - 34).coerceAtLeast(0)
	val slotWidth = maxOf(80f, coverHeight * 0.7f + 6f)
	return (widthDp / slotWidth).toInt().coerceIn(1, MOON_MAX_SLOTS)
}
