package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RouteStepTest {

    @Test fun distanceUpdatesAreTheSameTurn() {
        assertEquals(RouteStep.id("1,2 km", "Gira a la derecha"), RouteStep.id("850 m", "Gira a la derecha"))
        assertEquals(RouteStep.id("0.3 mi · Turn left onto Main St", ""), RouteStep.id("500 ft · Turn left onto Main St", ""))
        assertEquals(RouteStep.id("200米", "右转"), RouteStep.id("50米", "右转"))
    }

    @Test fun anotherInstructionIsAnotherTurn() {
        assertNotEquals(RouteStep.id("200 m", "Turn left"), RouteStep.id("200 m", "Turn right"))
    }
}
