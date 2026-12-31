package org.opencarproject.launcher.presentation.widget.bar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.opencarproject.launcher.core.model.GearStyle
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.pure.CarSignals
import org.opencarproject.launcher.core.pure.GearLever
import org.opencarproject.launcher.data.source.DriveReader
import org.opencarproject.launcher.data.source.ObdSource
import org.opencarproject.launcher.presentation.common.GearIndicator
import org.opencarproject.launcher.presentation.common.TurnSignal
import org.opencarproject.launcher.presentation.common.rememberVehicleSignals

/** [values] while they are [chosen] and the screen is on: the bar is always there, and what it collects the car is asked for. */
@OptIn(ExperimentalCoroutinesApi::class)
@Composable
internal fun <T> rememberCarValue(chosen: Boolean, values: () -> Flow<T?>): State<T?> {
    val context = LocalContext.current
    return produceState<T?>(null, chosen) {
        value = null
        if (chosen) DriveReader.screenOn(context).flatMapLatest { on -> if (on) values() else flowOf(null) }.collect { value = it }
    }
}

/** What there is at one side ([left] or right) of Home's top bar. The car is only asked while Home shows. */
@Composable
fun CarSignalsGroup(settings: LauncherSettings, left: Boolean, modifier: Modifier = Modifier, arrowSize: Dp = 40.dp) {
    val context = LocalContext.current
    val arrows = settings.turnSignalsOnTop(left)
    val hasLever = settings.leverOnTop(left)
    val signals by remember(arrows) { if (arrows) ObdSource.signals(context) else flowOf(null) }.collectAsStateWithLifecycle(null)
    val lever by remember(hasLever) { if (hasLever) ObdSource.lever(context) else flowOf(null) }.collectAsStateWithLifecycle(null)
    val reverse = rememberVehicleSignals().reverse
    CarSignalsRow(signals.takeIf { arrows }, shownLever(hasLever, reverse, lever), settings.gearStyle, arrows, modifier, arrowSize)
}

/** The gear [lever], if known, between the turn signals if there are [arrows]: dimmed while off, to look like one piece. */
@Composable
internal fun CarSignalsRow(signals: CarSignals?, lever: GearLever?, style: GearStyle, arrows: Boolean, modifier: Modifier = Modifier, arrowSize: Dp = 40.dp) {
    val idle = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
    Row(modifier, Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        if (arrows) TurnSignal(signals, right = false, size = arrowSize, idle = idle)
        if (lever != null) GearIndicator(lever, style)
        if (arrows) TurnSignal(signals, right = true, size = arrowSize, idle = idle)
    }
}

/** The reverse wire tells at once; the adapter, a few seconds later. */
internal fun shownLever(chosen: Boolean, reverse: Boolean, fromCar: GearLever?): GearLever? =
    if (!chosen) null else if (reverse) GearLever.REVERSE else fromCar
