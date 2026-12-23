package org.opencarproject.launcher.presentation.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.opencarproject.launcher.R
import org.opencarproject.launcher.presentation.common.VehicleIndicators
import org.opencarproject.launcher.core.model.ClimateState
import org.opencarproject.launcher.core.model.ClimateStatus
import org.opencarproject.launcher.core.model.ClimateTemp
import org.opencarproject.launcher.core.pure.ClimateProtocol
import org.opencarproject.launcher.data.source.ClimateSource

/** Seconds the bar stays after the last climate change. */
private const val SHOW_MS = 5_000L
private const val TEMP_BARS = 8

/** Cold-to-hot scale of the temperature bars (data colors, not theme text colors). */
private val Cold = Color(0xFF2F80ED)
private val Hot = Color(0xFFE53935)

/**
 * The launcher's own climate popup: when the climate changes it slides up at the bottom of the
 * home screen for a few seconds, with each side's temperature over blue-to-red bars and the fan.
 * Meant to replace the vendor's popup when that one is switched off. [docked] keeps it always on
 * screen as a full-width strip (the space reserved below every app by [ClimateOverlay]).
 */
@Composable
fun ClimateBar(modifier: Modifier = Modifier, docked: Boolean = false) {
    val context = LocalContext.current
    DisposableEffect(context) {
        ClimateSource.start(context)
        onDispose { ClimateSource.stop() }
    }
    val status by ClimateSource.status.collectAsStateWithLifecycle()
    val state = (status as? ClimateStatus.Ready)?.state
    var visible by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf<ClimateState?>(null) }
    LaunchedEffect(state) {
        // Only real changes: not the first reading after (re)connecting.
        val previous = shown
        shown = state ?: return@LaunchedEffect
        if (previous == null || previous == state) return@LaunchedEffect
        visible = true
        delay(SHOW_MS)
        visible = false
    }
    if (docked) {
        DockedStrip(shown ?: OFF, modifier)
        return
    }
    AnimatedVisibility(
        visible = visible && shown != null,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier,
    ) {
        shown?.let { BarContent(it) }
    }
}

@Composable
private fun BarContent(state: ClimateState) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
    ) {
        Row(
            Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            TempWithBars(state.leftTemp, state.power)
            ClimateCenter(state)
            TempWithBars(state.rightTemp, state.power)
        }
    }
}

/**
 * The docked strip, laid out like a modern car's bottom bar: no card, driver temperature at the
 * left edge (with the car tell-tales next to it), passenger temperature at the right edge, fan or
 * "Off" in the middle. Before the first climate frame it shows [OFF].
 */
@Composable
private fun DockedStrip(state: ClimateState, modifier: Modifier) {
    Box(
        modifier.fillMaxSize().background(Color.Black).padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
            TempWithBars(state.leftTemp, state.power)
            VehicleIndicators(Modifier.padding(start = 32.dp))
        }
        ClimateCenter(state)
        TempWithBars(state.rightTemp, state.power, Modifier.align(Alignment.CenterEnd))
    }
}

/** Air mode and fan while the climate is on, otherwise a dimmed "Off". */
@Composable
private fun ClimateCenter(state: ClimateState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (state.power) {
            AirModeIcon(state, size = 32.dp)
            Spacer(Modifier.width(12.dp))
            FanBars(state)
        } else {
            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.climate_off), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** What the docked strip shows before the car has reported any climate state. */
private val OFF = ClimateState(
    power = false, ac = false, auto = false, recirculation = false, dual = false,
    frontDefrost = false, rearDefrost = false, airWindshield = false, airFace = false, airFeet = false,
    fanSpeed = 0, leftTemp = ClimateTemp.Unknown, rightTemp = ClimateTemp.Unknown,
)

/**
 * "22°" over a horizontal strip of [TEMP_BARS] bars lit up to the temperature, blue (cold) to red
 * (hot). The bars are gray while the climate is off and hidden when the car doesn't report a
 * temperature for that zone.
 */
@Composable
private fun TempWithBars(temp: ClimateTemp, on: Boolean, modifier: Modifier = Modifier) {
    val warmth = ClimateProtocol.warmth(temp)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = when (temp) {
                ClimateTemp.Low -> stringResource(R.string.climate_temp_low)
                ClimateTemp.High -> stringResource(R.string.climate_temp_high)
                ClimateTemp.Unknown -> "--°"
                is ClimateTemp.Value -> (if (temp.degrees % 1f == 0f) temp.degrees.toInt().toString() else temp.degrees.toString()) + "°"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (warmth != null) {
            val lit = (warmth * (TEMP_BARS - 1)).toInt() + 1
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                val off = MaterialTheme.colorScheme.outlineVariant
                repeat(TEMP_BARS) { i ->
                    val target = if (on && i < lit) lerp(Cold, Hot, i / (TEMP_BARS - 1f)) else off
                    val color by animateColorAsState(target, tween(400), label = "bar$i")
                    Box(Modifier.size(width = 10.dp, height = 5.dp).background(color, RoundedCornerShape(3.dp)))
                }
            }
        }
    }
}
