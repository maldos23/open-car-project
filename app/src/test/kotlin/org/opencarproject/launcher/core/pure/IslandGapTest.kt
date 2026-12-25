package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IslandGapTest {

    @Test fun nearestSideElementLimitsTheWidth() {
        // Bar 0..1000, weather on the left up to 300 (200 from center), scene on the right from 750.
        assertEquals(380f, IslandGap.width(500f, listOf(0f to 300f, 750f to 1000f), 10f)!!, 0f)
    }

    @Test fun hiddenAndCenteredElementsAreIgnored() {
        assertNull(IslandGap.width(500f, listOf(0f to 0f, 400f to 600f), 10f))
        assertEquals(780f, IslandGap.width(500f, listOf(400f to 600f, 900f to 1000f), 10f)!!, 0f)
    }

    @Test fun neverNegative() {
        assertEquals(0f, IslandGap.width(500f, listOf(0f to 499f), 10f)!!, 0f)
    }

    private val bar = 0f to 1000f
    private val dial = 440f to 560f
    private fun spot(vararg sides: Pair<Float, Float>, speedometer: Pair<Float, Float>? = dial, min: Float = 240f) =
        IslandGap.spot(bar, sides.toList(), speedometer, min, 10f)

    @Test fun withoutACenteredSpeedometerItStaysCentered() {
        assertEquals(IslandSpot(maxWidth = 380f), spot(0f to 300f, 750f to 1000f, speedometer = 750f to 1000f))
        // Centered weather still shares the middle.
        assertEquals(IslandSpot(), spot(dial, speedometer = null))
        assertEquals(IslandSpot(), spot(0f to 0f, speedometer = 0f to 0f))
    }

    @Test fun centeredSpeedometerSendsItToTheFreeSide() {
        // Weather on the left, free on the right (570..1000), and the other way around.
        assertEquals(IslandSpot(offset = 285f, maxWidth = 430f), spot(0f to 300f, dial))
        assertEquals(IslandSpot(offset = -285f, maxWidth = 430f), spot(dial, 700f to 1000f))
    }

    @Test fun equalSidesGoRightEvenIfTheSpeedometerIsAPixelOff() {
        assertEquals(true, spot(dial).offset > 0f)
        assertEquals(true, spot(441f to 561f, speedometer = 441f to 561f).offset > 0f)
    }

    @Test fun withoutRoomOnEitherSideItGoesBelow() {
        assertEquals(IslandSpot(below = true), spot(0f to 300f, dial, 750f to 1000f))
        assertEquals(IslandSpot(below = true), spot(dial, min = 500f))
    }

    @Test fun neverOverlapsAnything() {
        for (w in 0..400 step 20) for (e in 600..1000 step 20) {
            val sides = listOf(0f to w.toFloat(), dial, e.toFloat() to 1000f)
            val spot = IslandGap.spot(bar, sides, dial, 100f, 10f)
            if (spot.below) continue
            val left = 500f + spot.offset - spot.maxWidth!! / 2
            val right = left + spot.maxWidth!!
            sides.filter { it.second > it.first }.forEach { (l, r) -> assertEquals("$w $e", true, right <= l || left >= r) }
        }
    }
}
