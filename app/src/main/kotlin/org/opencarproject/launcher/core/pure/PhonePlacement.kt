package org.opencarproject.launcher.core.pure

import org.opencarproject.launcher.core.model.GearStyle
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.LeverPosition
import org.opencarproject.launcher.core.model.TurnSignalsPosition
import org.opencarproject.launcher.core.model.WeatherPosition

/**
 * Where what Home's top bar shows goes while a phone (Android Auto / CarPlay) fills the middle of Home:
 * the speedometer up, to the status bar, and the gear lever down, with the turn signals if they are around it.
 */
object PhonePlacement {

    /** Shorter status bars leave the figure too small to read at a glance: the speedometer stays where it was. */
    const val MIN_STATUS_BAR_DP = 30f

    /** Half of the dock's middle, always left to the island, with a margin. */
    private const val CENTER_DP = 128f

    /** Between the lever's slot and what is next to it. */
    const val DOCK_GAP_DP = 16

    /** Home's top bar has a speedometer to move: a centered weather hides the scene, and its dial with it. */
    fun hasSpeed(settings: LauncherSettings): Boolean =
        settings.showSpeedDial && !(settings.speedScene && settings.weatherPosition == WeatherPosition.CENTER)

    fun speedInStatusBar(settings: LauncherSettings, statusBarDp: Float): Boolean =
        hasSpeed(settings) && statusBarDp >= MIN_STATUS_BAR_DP

    fun hasLever(settings: LauncherSettings): Boolean = settings.barGearLever && settings.leverPlace.top

    /** The turn signals are drawn around the lever of the top bar, whether chosen so or by sharing its side. */
    fun arrowsAroundLever(settings: LauncherSettings): Boolean =
        hasLever(settings) && settings.turnSignalsOnTop(settings.leverPlace.left)

    /** The lever in the docked bar, at the side it had. Turn signals of their own stay where they are. */
    fun leverInBar(settings: LauncherSettings): LauncherSettings =
        if (!settings.bottomBar || !hasLever(settings)) settings
        else settings.copy(
            leverPosition = if (settings.leverPlace.left) LeverPosition.BOTTOM_LEFT else LeverPosition.BOTTOM_RIGHT,
            turnSignalsPosition = if (arrowsAroundLever(settings)) TurnSignalsPosition.WITH_LEVER else settings.turnSignalsPlace,
        )

    /** What is left for the top bar once the speedometer ([speed]) and the lever ([lever]) have moved. */
    fun topBar(settings: LauncherSettings, speed: Boolean, lever: Boolean): LauncherSettings {
        val quiet = if (speed) settings.copy(speedScene = false, showSpeedDial = false) else settings
        if (!lever || !hasLever(settings)) return quiet
        return quiet.copy(
            barGearLever = false,
            barTurnSignals = settings.barTurnSignals && !arrowsAroundLever(settings),
            // Resolved now: without the lever it could mean another place.
            turnSignalsPosition = settings.turnSignalsPlace,
        )
    }

    /**
     * Room for the lever at the left of Home's dock, [dockDp] wide, next to the [apps] button ([iconDp], 0 if hidden)
     * and a clock [clockDp] wide (0 if hidden). It never reaches the middle, where the island goes: where it would,
     * all gears become one, and then the clock gives way. `null` if it doesn't fit even so.
     * From nominal sizes, not measured ones, so that nothing moves at ten o'clock.
     */
    fun dockSlot(dockDp: Float, iconDp: Float, clockDp: Float, style: GearStyle, arrows: Boolean, fontScale: Float = 1f): DockSlot? {
        val room = dockDp / 2 - CENTER_DP - 16 - iconDp - DOCK_GAP_DP
        fun slot(style: GearStyle, clock: Boolean): DockSlot? {
            val width = (if (style == GearStyle.ALL_GEARS) 140 else 64) * fontScale.coerceAtLeast(1f) + if (arrows) 72 else 0
            return DockSlot(width, style, clock).takeIf { width + (if (clock) clockDp else 0f) <= room }
        }
        val one = if (style == GearStyle.ALL_GEARS) GearStyle.PLATE else style
        return slot(style, clock = true) ?: slot(one, clock = true) ?: slot(one, clock = false)
    }
}

/** Place of the lever in the dock: its [widthDp], kept also while the car says nothing, and whether the [clock] still fits. */
data class DockSlot(val widthDp: Float, val style: GearStyle, val clock: Boolean)
