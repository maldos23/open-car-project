package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupMathTest {
    @Test
    fun onlyAProcessBornWithTheSystemCountsAsBoot() {
        assertTrue(StartupMath.isBoot(25_000))
        assertFalse(StartupMath.isBoot(3_600_000))
    }

    @Test
    fun contentFitsInsideKeepingItsProportions() {
        assertEquals(1920 to 1080, StartupMath.fitInside(1920, 1080, 1920, 1200))
        assertEquals(960 to 540, StartupMath.fitInside(1920, 1080, 1024, 540))
        assertEquals(600 to 1200, StartupMath.fitInside(500, 1000, 1920, 1200))
    }

    @Test
    fun unknownSizeFillsTheScreen() {
        assertEquals(1920 to 1200, StartupMath.fitInside(0, 0, 1920, 1200))
    }
}
