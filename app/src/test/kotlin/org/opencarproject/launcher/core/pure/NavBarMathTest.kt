package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.opencarproject.launcher.core.model.NavBarAlign

class NavBarMathTest {

    @Test
    fun `the bar takes what the system keeps out of the apps`() {
        assertEquals(NavBarBounds(0, 672, 1280, 48), NavBarMath.bounds(1280, 720, left = 0, right = 1280, bottom = 672))
        assertEquals(NavBarBounds(1208, 0, 72, 720), NavBarMath.bounds(1280, 720, left = 0, right = 1208, bottom = 720))
        assertEquals(NavBarBounds(0, 0, 72, 720), NavBarMath.bounds(1280, 720, left = 72, right = 1280, bottom = 720))
    }

    @Test
    fun `no bar when apps fill the display or nothing was measured yet`() {
        assertNull(NavBarMath.bounds(1280, 720, left = 0, right = 1280, bottom = 720))
        assertNull(NavBarMath.bounds(1280, 720, left = 0, right = 0, bottom = 0))
        assertNull(NavBarMath.bounds(0, 0, left = 0, right = 0, bottom = 0))
    }

    @Test
    fun `the docked climate bar keeps its strip below the buttons`() {
        fun bottom(apps: Int, reserved: Int = 26) = NavBarMath.usableBottom(720, apps, reserved, barHeight = 48)
        assertEquals(694, bottom(apps = 646)) // Buttons above the strip.
        assertEquals(694, bottom(apps = 694)) // Full-screen app: only the strip is left, no buttons.
        assertEquals(720, bottom(apps = 672)) // The strip could not be reserved.
        assertEquals(720, bottom(apps = 672, reserved = 0))
    }

    @Test
    fun `whatever is taller than a bar is a keyboard`() {
        fun keyboard(gap: Int, bar: Int = 48) = NavBarMath.hasKeyboard(gap, bar, fallback = 96)
        assertFalse(keyboard(gap = 0))
        assertFalse(keyboard(gap = 48))
        assertFalse(keyboard(gap = 56)) // Firmware bars don't always match the dimension.
        assertTrue(keyboard(gap = 96)) // The strip of a hardware keyboard.
        assertTrue(keyboard(gap = 318)) // Under 30 % of a tall screen.
        assertFalse(keyboard(gap = 72, bar = 0))
        assertTrue(keyboard(gap = 200, bar = 0))
    }

    @Test
    fun `buttons follow a swipe with growing resistance`() {
        assertEquals(0f, NavBarMath.rubberBand(0f, 40f), 0f)
        val near = NavBarMath.rubberBand(20f, 40f)
        val far = NavBarMath.rubberBand(400f, 40f)
        assertTrue(near > 10f && near < 20f)
        assertTrue(far > near && far <= 40f)
        assertEquals(-near, NavBarMath.rubberBand(-20f, 40f), 0f)
    }

    private fun offsets(align: NavBarAlign, count: Int = 3, length: Float = 1200f, slot: Float = 100f) =
        List(count) { NavBarMath.offset(it, count, length, slot, align) }

    @Test
    fun `buttons sit at either end, in the middle or spread out`() {
        assertEquals(listOf(0f, 100f, 200f), offsets(NavBarAlign.START))
        assertEquals(listOf(450f, 550f, 650f), offsets(NavBarAlign.CENTER))
        assertEquals(listOf(900f, 1000f, 1100f), offsets(NavBarAlign.END))
        assertEquals(listOf(150f, 550f, 950f), offsets(NavBarAlign.SPREAD))
    }

    @Test
    fun `buttons shrink instead of leaving a short bar`() {
        assertEquals(100f, NavBarMath.slot(3, 1200f, 100f), 0f)
        assertEquals(60f, NavBarMath.slot(4, 240f, 100f), 0f)
        NavBarAlign.entries.forEach { align ->
            assertEquals(listOf(0f, 60f, 120f, 180f), offsets(align, count = 4, length = 240f, slot = 60f))
        }
    }
}
