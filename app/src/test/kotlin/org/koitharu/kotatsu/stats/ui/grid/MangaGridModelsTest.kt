package org.koitharu.kotatsu.stats.ui.grid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class MangaGridModelsTest {
	@Test fun featuredTitlesAreUniqueAndEmptySlotsStayAddressable() {
		val slots = seedGridSlots(listOf(7L, 7L, 5L)) { it }
		assertEquals(9, slots.size)
		assertEquals(listOf(7L, 5L), slots.filterNotNull())
		assertEquals(7L, swapGridSlots(slots, 0, 8)[8] ?: -1L)
		assertEquals(3L, replaceGridSlot(slots, 8, 3L)[8] ?: -1L)
		assertSame(slots, swapGridSlots(slots, -1, 3))
	}

	@Test fun indexHasSpaceForLegendAndFilenameCannotContainPathSeparators() {
		assertEquals(GridAspectRatio.FEED_4_5, resolveEffectiveRatioForLayout(GridLayoutMode.ARCHIVIST_INDEX, GridAspectRatio.SQUARE_1_1))
		assertEquals(GridAspectRatio.SQUARE_1_1, resolveEffectiveRatioForLayout(GridLayoutMode.CLASSIC_3X3, GridAspectRatio.SQUARE_1_1))
		assertEquals("manwha-3x3-my-grid-10", buildGridFilename("../MY / GRID 💬", 10L))
	}
}
