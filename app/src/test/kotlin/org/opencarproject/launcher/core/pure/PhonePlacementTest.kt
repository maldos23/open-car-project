package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.opencarproject.launcher.core.model.GearStyle
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.LeverPosition
import org.opencarproject.launcher.core.model.TurnSignalsPosition
import org.opencarproject.launcher.core.model.WeatherPosition

class PhonePlacementTest {

    private val docked = LauncherSettings(climateBar = true, climateBarEverywhere = true, climateBarDocked = true)
    private val car = LauncherSettings(barGearLever = true, barTurnSignals = true)

    /** Every way to place the lever and the turn signals, with and without the docked bar. */
    private val all = listOf(LauncherSettings(), docked).flatMap { base ->
        LeverPosition.entries.flatMap { lever ->
            TurnSignalsPosition.entries.flatMap { signals ->
                listOf(true to true, true to false, false to true).map { (hasLever, hasSignals) ->
                    base.copy(barGearLever = hasLever, barTurnSignals = hasSignals, leverPosition = lever, turnSignalsPosition = signals)
                }
            }
        }
    }

    private fun LauncherSettings.leverOnTop() = leverOnTop(true) || leverOnTop(false)
    private fun LauncherSettings.signalsOnTop() = turnSignalsOnTop(true) || turnSignalsOnTop(false)

    @Test fun theLeverIsNeverTwiceNorLost() = all.forEach { s ->
        val top = PhonePlacement.topBar(s, speed = false, lever = true)
        assertFalse("$s", top.leverOnTop())
        if (s.bottomBar && s.barGearLever) assertFalse("$s", PhonePlacement.leverInBar(s).leverPlace.top)
    }

    @Test fun theTurnSignalsAreInOnePlace() = all.filter { it.barTurnSignals }.forEach { s ->
        val top = PhonePlacement.topBar(s, speed = false, lever = true)
        val together = PhonePlacement.arrowsAroundLever(s)
        assertEquals("$s", s.signalsOnTop() && !together, top.signalsOnTop())
        if (!together) for (left in listOf(true, false)) assertEquals("$s", s.turnSignalsOnTop(left), top.turnSignalsOnTop(left))
        if (s.bottomBar) assertEquals("$s", top.signalsOnTop(), PhonePlacement.leverInBar(s).signalsOnTop())
    }

    @Test fun keepsItsSideInTheBar() {
        for (left in listOf(true, false)) {
            val s = docked.copy(barGearLever = true, leverPosition = if (left) LeverPosition.TOP_LEFT else LeverPosition.TOP_RIGHT)
            assertEquals(left, PhonePlacement.leverInBar(s).leverPlace.left)
        }
    }

    @Test fun whatIsAlreadyAtTheBottomStays() {
        val s = docked.copy(barGearLever = true, barTurnSignals = true, leverPosition = LeverPosition.BOTTOM_RIGHT)
        assertSame(s, PhonePlacement.leverInBar(s))
        assertSame(s, PhonePlacement.topBar(s, speed = false, lever = true))
    }

    @Test fun signalsOnTheLeversSideGoWithIt() {
        val s = docked.copy(barGearLever = true, barTurnSignals = true, leverPosition = LeverPosition.TOP_LEFT, turnSignalsPosition = TurnSignalsPosition.TOP_LEFT)
        assertEquals(TurnSignalsPosition.WITH_LEVER, PhonePlacement.leverInBar(s).turnSignalsPlace)
        // On the other side they are on their own.
        val apart = s.copy(turnSignalsPosition = TurnSignalsPosition.TOP_RIGHT)
        assertEquals(TurnSignalsPosition.TOP_RIGHT, PhonePlacement.leverInBar(apart).turnSignalsPlace)
        assertTrue(PhonePlacement.topBar(apart, speed = false, lever = true).turnSignalsOnTop(left = false))
    }

    @Test fun signalsWithoutLeverStay() {
        val s = LauncherSettings(barTurnSignals = true)
        assertSame(s, PhonePlacement.topBar(s, speed = false, lever = true))
    }

    @Test fun speedNeedsADialAndRoom() {
        val dial = LauncherSettings(speedScene = false, showSpeedDial = true)
        assertTrue(PhonePlacement.speedInStatusBar(dial, 48f))
        assertFalse(PhonePlacement.speedInStatusBar(dial, 24f))
        assertFalse(PhonePlacement.speedInStatusBar(dial, 0f))
        assertFalse(PhonePlacement.speedInStatusBar(dial.copy(showSpeedDial = false, speedScene = true), 48f))
        val scene = dial.copy(speedScene = true, weatherPosition = WeatherPosition.LEFT)
        assertTrue(PhonePlacement.speedInStatusBar(scene, 48f))
        assertFalse(PhonePlacement.speedInStatusBar(scene.copy(weatherPosition = WeatherPosition.CENTER), 48f))
        val top = PhonePlacement.topBar(scene, speed = true, lever = false)
        assertFalse(top.speedScene || top.showSpeedDial)
    }

    @Test fun theDockSlotNeverReachesTheIsland() {
        for (dock in 500..2000 step 10) for (style in GearStyle.entries) for (arrows in listOf(true, false)) for (clock in listOf(0f, 110f, 160f)) {
            val slot = PhonePlacement.dockSlot(dock.toFloat(), 56f, clock, style, arrows) ?: continue
            val end = 16 + 56 + (if (slot.clock) clock else 0f) + PhonePlacement.DOCK_GAP_DP + slot.widthDp
            assertTrue("$dock $slot", end <= dock / 2f - 120)
        }
    }

    @Test fun theDockGivesUpTheOtherGearsAndThenTheClock() {
        fun slot(screen: Int, style: GearStyle, arrows: Boolean = true) = PhonePlacement.dockSlot(screen - 32f, 56f, 110f, style, arrows)
        assertEquals(DockSlot(212f, GearStyle.ALL_GEARS, clock = true), slot(1280, GearStyle.ALL_GEARS))
        assertEquals(DockSlot(136f, GearStyle.PLATE, clock = true), slot(1024, GearStyle.ALL_GEARS))
        assertEquals(DockSlot(136f, GearStyle.OUTLINE, clock = false), slot(800, GearStyle.OUTLINE))
        assertNull(slot(600, GearStyle.PLATE))
    }

    @Test fun theChoicesAreNotTouched() {
        val before = car.copy()
        PhonePlacement.topBar(car, speed = true, lever = true)
        assertEquals(before, car)
    }
}
