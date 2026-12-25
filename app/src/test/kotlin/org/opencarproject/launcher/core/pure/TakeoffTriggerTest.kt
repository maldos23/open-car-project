package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TakeoffTriggerTest {

    private val trigger = TakeoffTrigger()

    private fun at(seconds: Int, kmh: Float) = trigger.update(kmh, 120, seconds * 1000L)

    @Test
    fun firesOnceWhenReachingTheThreshold() {
        assertFalse(at(0, 0f))
        assertFalse(at(1, 119f))
        assertTrue(at(2, 120f))
        assertFalse(at(3, 130f))
    }

    @Test
    fun hoveringAroundTheThresholdDoesNotReplay() {
        assertTrue(at(0, 121f))
        assertFalse(at(30, 115f))
        assertFalse(at(60, 121f))
    }

    @Test
    fun aMomentAtZeroDoesNotReplay() {
        assertTrue(at(0, 130f))
        assertFalse(at(60, 0f))
        assertFalse(at(64, 130f))
    }

    @Test
    fun firesAgainAfterSlowingDownForAWhile() {
        assertTrue(at(0, 130f))
        assertFalse(at(60, 80f))
        assertTrue(at(75, 125f))
    }
}
