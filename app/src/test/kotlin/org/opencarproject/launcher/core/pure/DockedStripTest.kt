package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DockedStripTest {

    private fun buttons(gap: Int) = DockedStrip.hasButtons(gap, height = 52, maxBar = 96)

    @Test
    fun `the whole strip is reserved only below system buttons`() {
        assertEquals(26, DockedStrip.reserve(52, buttons = false))
        assertEquals(52, DockedStrip.reserve(52, buttons = true))
    }

    @Test
    fun `buttons are seen with and without a reservation`() {
        assertTrue(buttons(gap = 48))
        assertTrue(buttons(gap = 26 + 48))
        assertTrue(buttons(gap = 52 + 48))
    }

    @Test
    fun `a reservation alone or a keyboard are not buttons`() {
        assertFalse(buttons(gap = 0))
        assertFalse(buttons(gap = 26))
        assertFalse(buttons(gap = 52))
        assertFalse(buttons(gap = 376))
    }
}
