package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelFontTest {

    @Test
    fun fonts_coverWhatTheSpeedometerShows() {
        assertTrue(PixelFont.LARGE.supports("0123456789GPS"))
        assertTrue(PixelFont.SMALL.supports(SpeedUnits.label(mph = false).uppercase()))
        assertTrue(PixelFont.SMALL.supports(SpeedUnits.label(mph = true).uppercase()))
        assertFalse(PixelFont.LARGE.supports("?"))
    }

    @Test
    fun width_countsTheGaps() {
        assertEquals(0, PixelFont.LARGE.width(""))
        assertEquals(5, PixelFont.LARGE.width("8"))
        assertEquals(17, PixelFont.LARGE.width("120"))
    }

    @Test
    fun forEachPixel_staysInsideTheTextAndSkipsUnknown() {
        var count = 0
        PixelFont.LARGE.forEachPixel("88?") { x, y ->
            assertTrue(x in 0 until PixelFont.LARGE.width("88"))
            assertTrue(y in 0 until 7)
            count++
        }
        assertTrue(count > 0)
    }

    @Test
    fun digits_areDistinct() {
        val shapes = ('0'..'9').map { digit -> buildSet { PixelFont.LARGE.forEachPixel("$digit") { x, y -> add(x to y) } } }
        assertEquals(10, shapes.toSet().size)
    }
}
