package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TakeoffMathTest {

    @Test
    fun startsAndEndsAtRest() {
        for (p in listOf(0f, 1f)) {
            assertEquals(0f, TakeoffMath.offset(p), 1e-4f)
            assertEquals(1f, TakeoffMath.scale(p), 1e-4f)
            assertEquals(0f, TakeoffMath.shake(p), 1e-4f)
            assertEquals(0f, TakeoffMath.thrust(p), 1e-4f)
            assertEquals(0f, TakeoffMath.space(p), 1e-4f)
            assertEquals(0f, TakeoffMath.warp(p), 1e-4f)
        }
    }

    @Test
    fun shakesInPlaceBeforeLifting() {
        assertEquals(0f, TakeoffMath.offset(TakeoffMath.IGNITION_END), 1e-4f)
        assertEquals(1f, TakeoffMath.shake(TakeoffMath.IGNITION_END), 1e-4f)
        assertEquals(1f, TakeoffMath.thrust(TakeoffMath.IGNITION_END), 1e-4f)
    }

    @Test
    fun spaceIsOpaqueWheneverTheScreenIsClearlyOutOfPlace() {
        for (i in 0..1000) {
            val p = i / 1000f
            if (kotlin.math.abs(TakeoffMath.offset(p)) > 0.02f) assertEquals(1f, TakeoffMath.space(p), 1e-4f)
        }
    }

    @Test
    fun jumpsFromAboveToBelowOnlyWhileOutOfView() {
        // The scaled screen is out of view when its near edge is past the display's edge.
        val before = TakeoffMath.LANDING_START - 1e-4f
        val after = TakeoffMath.LANDING_START
        assertTrue(TakeoffMath.offset(before) + 0.5f + TakeoffMath.scale(before) / 2 < 0f)
        assertTrue(TakeoffMath.offset(after) + 0.5f - TakeoffMath.scale(after) / 2 > 1f)
    }

    @Test
    fun speedShowsOnlyWhileTheScreenIsAway() {
        assertEquals(0f, TakeoffMath.readout(TakeoffMath.IGNITION_END), 1e-4f)
        assertEquals(1f, TakeoffMath.readout(TakeoffMath.LIFT_END), 1e-4f)
        assertEquals(1f, TakeoffMath.readout(TakeoffMath.LANDING_START), 1e-4f)
        assertEquals(0f, TakeoffMath.readout(1f), 1e-4f)
    }

    @Test
    fun demoSpeedClimbsToTheTargetAndHolds() {
        assertEquals(0f, TakeoffMath.demoSpeed(0f), 1e-4f)
        assertEquals(1f, TakeoffMath.demoSpeed(TakeoffMath.LANDING_START), 1e-4f)
    }

    @Test
    fun crossingOnlyExistsInsideItsWindow() {
        assertNull(TakeoffMath.crossing(0.2f, 0.3f, 0.5f))
        assertEquals(0.5f, TakeoffMath.crossing(0.4f, 0.3f, 0.5f)!!, 1e-4f)
        assertNull(TakeoffMath.crossing(0.6f, 0.3f, 0.5f))
    }

    @Test
    fun distanceNeverGoesBack() {
        val steps = (0..100).map { TakeoffMath.distance(it / 100f) }
        assertTrue(steps.zipWithNext().all { (a, b) -> b >= a })
        assertEquals(1f, steps.last(), 1e-4f)
    }
}
