package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardSpaceTest {

    @Test
    fun `system bars and the reserved strip are not a keyboard`() {
        assertFalse(KeyboardSpace.isKeyboardOpen(displayPx = 600, freePx = 600))
        assertFalse(KeyboardSpace.isKeyboardOpen(displayPx = 600, freePx = 600 - 24 - 48 - 26))
    }

    @Test
    fun `a keyboard is detected`() = assertTrue(KeyboardSpace.isKeyboardOpen(displayPx = 600, freePx = 204))

    @Test
    fun `an unknown display height is not a keyboard`() = assertFalse(KeyboardSpace.isKeyboardOpen(0, 0))
}
