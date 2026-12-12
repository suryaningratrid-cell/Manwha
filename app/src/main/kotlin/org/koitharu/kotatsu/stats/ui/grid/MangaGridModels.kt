// Adapted from Mochiku (Apache-2.0); see docs/mochiku-port.md for attribution.
package org.koitharu.kotatsu.stats.ui.grid

internal const val MANGA_GRID_SLOT_COUNT = 9

internal enum class GridLayoutMode { CLASSIC_3X3, ARCHIVIST_INDEX, HERO_1_PLUS_8 }
internal enum class GridFinish { INK_DARK, PAPER_CREAM }

internal enum class GridAspectRatio(
    val ratio: Float,
    val widthPx: Int,
    val heightPx: Int,
    val label: String,
) {
    SQUARE_1_1(1f, 1440, 1440, "1:1"),
    FEED_4_5(4f / 5f, 1440, 1800, "4:5"),
    STORY_9_16(9f / 16f, 1440, 2560, "9:16"),
}

internal fun <T, K> seedGridSlots(candidates: List<T>, key: (T) -> K): List<T?> {
    val seeds = candidates.asSequence().distinctBy(key).take(MANGA_GRID_SLOT_COUNT).toList()
    return List(MANGA_GRID_SLOT_COUNT) { seeds.getOrNull(it) }
}

internal fun <T> swapGridSlots(
    slots: List<T>,
    fromIndex: Int,
    toIndex: Int,
): List<T> {
    if (fromIndex !in slots.indices || toIndex !in slots.indices || fromIndex == toIndex) {
        return slots
    }
    return slots.toMutableList().apply {
        val temp = this[fromIndex]
        this[fromIndex] = this[toIndex]
        this[toIndex] = temp
    }
}

internal fun <T> replaceGridSlot(
    slots: List<T>,
    index: Int,
    replacement: T,
): List<T> {
    if (index !in slots.indices) return slots
    return slots.toMutableList().apply {
        this[index] = replacement
    }
}

internal fun resolveEffectiveRatioForLayout(
    layout: GridLayoutMode,
    currentRatio: GridAspectRatio,
): GridAspectRatio {
    return if (layout == GridLayoutMode.ARCHIVIST_INDEX && currentRatio == GridAspectRatio.SQUARE_1_1) {
        GridAspectRatio.FEED_4_5
    } else {
        currentRatio
    }
}

private val FILENAME_UNSAFE_REGEX = Regex("[^a-z0-9]+")

internal fun buildGridFilename(title: String, timestampMs: Long): String {
    val slug = title
        .lowercase()
        .replace(FILENAME_UNSAFE_REGEX, "-")
        .trim('-')
        .take(28)
        .trimEnd('-')
    return if (slug.isEmpty()) {
        "manwha-3x3-$timestampMs"
    } else {
        "manwha-3x3-$slug-$timestampMs"
    }
}
