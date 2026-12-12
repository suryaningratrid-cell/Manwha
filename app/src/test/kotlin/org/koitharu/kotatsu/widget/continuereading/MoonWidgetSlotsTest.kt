package org.koitharu.kotatsu.widget.continuereading

import org.junit.Assert.assertEquals
import org.junit.Test

class MoonWidgetSlotsTest {
	@Test fun slotCountFollowsWidthAndHeight() {
		assertEquals(1, moonWidgetSlotCount(150, 100))
		assertEquals(3, moonWidgetSlotCount(250, 110))
		assertEquals(4, moonWidgetSlotCount(440, 125))
		assertEquals(2, moonWidgetSlotCount(250, 210))
		assertEquals(4, moonWidgetSlotCount(1000, 120))
	}
}
