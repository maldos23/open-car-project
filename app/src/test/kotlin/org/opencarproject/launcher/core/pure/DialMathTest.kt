package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialMathTest {

    @Test
    fun scaleEnd_isRoundAndLeavesRoomPastTheRedline() {
        assertEquals(120, DialMath.scaleEnd(90f))
        assertEquals(280, DialMath.scaleEnd(200f))
        assertEquals(40, DialMath.scaleEnd(0f))
        for (redline in 15..200) {
            val end = DialMath.scaleEnd(redline.toFloat())
            assertEquals(0, end % 20)
            assertTrue("$redline -> $end", end > redline)
        }
    }

    @Test
    fun fraction_isPinnedToTheScale() {
        assertEquals(0.5f, DialMath.fraction(60f, 120), 0.001f)
        assertEquals(1f, DialMath.fraction(300f, 120), 0f)
        assertEquals(0f, DialMath.fraction(-5f, 120), 0f)
        assertEquals(0f, DialMath.fraction(50f, 0), 0f)
    }

    @Test
    fun litSegments_showsAnyMovement() {
        assertEquals(0, DialMath.litSegments(0f, 10))
        assertEquals(1, DialMath.litSegments(0.02f, 10))
        assertEquals(5, DialMath.litSegments(0.5f, 10))
        assertEquals(10, DialMath.litSegments(2f, 10))
    }

    @Test
    fun drums_restOnTheRoundedValue() {
        fun read(v: Float) = listOf(100, 10, 1).map { DialMath.drum(v, it) }
        assertEquals(listOf(0f, 8f, 7f), read(87.3f))
        assertEquals(listOf(0f, 8f, 8f), read(87.7f))
        // 99.8 reads 100: every drum rolled over to the next digit (10 is drawn as 0).
        assertEquals(listOf(1f, 10f, 10f), read(99.8f))
    }

    @Test
    fun drums_rollTogetherOnlyOnCarry() {
        assertEquals(3.5f, DialMath.drum(23.5f, 1), 0.01f)
        assertEquals(2f, DialMath.drum(23.5f, 10), 0f)
        assertEquals(2.5f, DialMath.drum(29.5f, 10), 0.01f)
    }

    @Test
    fun sevenSegment_digitsAreDistinct() {
        val digits = ('0'..'9').map { SevenSegment.segments(it).toSet() }
        assertEquals(10, digits.toSet().size)
        assertTrue("GPS".all { SevenSegment.segments(it).isNotEmpty() })
        assertEquals("", SevenSegment.segments('?'))
    }
}
