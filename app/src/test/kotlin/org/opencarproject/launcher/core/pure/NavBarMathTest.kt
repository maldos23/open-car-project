package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavBarMathTest {

    @Test
    fun `the bar takes what the system keeps below the apps`() {
        assertEquals(NavBarBounds(0, 672, 1280, 48), NavBarMath.bounds(1280, 720, appBottom = 672))
    }

    @Test
    fun `no bar when apps reach the bottom edge or nothing was measured yet`() {
        assertNull(NavBarMath.bounds(1280, 720, appBottom = 720))
        assertNull(NavBarMath.bounds(1280, 720, appBottom = 0))
        assertNull(NavBarMath.bounds(0, 0, appBottom = 0))
    }
}
