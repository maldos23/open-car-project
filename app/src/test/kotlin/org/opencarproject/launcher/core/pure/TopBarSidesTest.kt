package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.opencarproject.launcher.core.model.WeatherPosition
import org.opencarproject.launcher.core.model.WeatherPosition.CENTER
import org.opencarproject.launcher.core.model.WeatherPosition.LEFT
import org.opencarproject.launcher.core.model.WeatherPosition.RIGHT

class TopBarSidesTest {

    @Test
    fun withoutAChoice_goesOppositeTheWeather() {
        assertEquals(RIGHT, TopBarSides.speedometer(null, LEFT))
        assertEquals(RIGHT, TopBarSides.speedometer(null, CENTER))
        assertEquals(LEFT, TopBarSides.speedometer(null, RIGHT))
    }

    @Test
    fun neverSharesTheWeathersSpot() {
        for (weather in WeatherPosition.entries) for (chosen in WeatherPosition.entries + null) {
            assertNotEquals(weather, TopBarSides.speedometer(chosen, weather))
            for (target in WeatherPosition.entries) {
                val moved = TopBarSides.weatherAfterMovingSpeedometer(target, chosen, weather)
                assertEquals(target, TopBarSides.speedometer(target, moved))
                val dial = TopBarSides.speedometerAfterMovingWeather(target, chosen, weather)
                assertNotEquals(target, TopBarSides.speedometer(dial, target))
            }
        }
    }

    @Test
    fun movingOntoTheOther_swapsThem() {
        assertEquals(RIGHT, TopBarSides.weatherAfterMovingSpeedometer(LEFT, null, LEFT))
        assertEquals(LEFT, TopBarSides.weatherAfterMovingSpeedometer(CENTER, null, LEFT))
        assertEquals(LEFT, TopBarSides.speedometerAfterMovingWeather(CENTER, CENTER, LEFT))
        assertEquals(CENTER, TopBarSides.speedometerAfterMovingWeather(RIGHT, CENTER, LEFT))
        assertNull(TopBarSides.speedometerAfterMovingWeather(RIGHT, null, LEFT))
    }
}
