package org.opencarproject.launcher.presentation.widget.bar

import android.os.SystemClock
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.BarView
import org.opencarproject.launcher.core.model.ClimateState
import org.opencarproject.launcher.core.model.ClimateStatus
import org.opencarproject.launcher.core.model.ClimateTemp
import org.opencarproject.launcher.core.model.GearStyle
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.TurnSignalsPosition
import org.opencarproject.launcher.core.pure.BarViewPicker
import org.opencarproject.launcher.core.pure.PhonePlacement
import org.opencarproject.launcher.data.source.ClimateSource
import org.opencarproject.launcher.data.source.MediaSessionSource
import org.opencarproject.launcher.data.source.NowPlaying
import org.opencarproject.launcher.data.source.ObdSource
import org.opencarproject.launcher.data.source.PhoneLinkSource
import org.opencarproject.launcher.presentation.common.TurnSignal
import org.opencarproject.launcher.presentation.common.VehicleIndicators
import org.opencarproject.launcher.presentation.common.rememberVehicleSignals
import org.opencarproject.launcher.presentation.widget.ClimateOverlay
import org.opencarproject.launcher.presentation.widget.FloatingIsland
import org.opencarproject.launcher.presentation.widget.TempWithBars
import org.opencarproject.launcher.presentation.widget.VolumeOverlay

private const val FADE_MS = 200

/** Room for the temperature and both tell-tales at the left edge. */
private val EDGE_WIDTH = 220.dp

/** Room for a turn signal at each side of the centre. */
private val SIGNAL_WIDTH = 60.dp

/** The turn signals next to the lever, smaller to leave room for the centre. */
internal val LEVER_ARROW = 28.dp

/** Room for a temperature with its gap, and for the headlights. */
private val TEMP_WIDTH = 142.dp
private val HEADLIGHTS_WIDTH = 44.dp

/** From this width there is room for [GearStyle.ALL_GEARS]. */
private const val WIDE_BAR_DP = 1_100

/** The most each edge takes, with the gear lever at one of them: the centre leaves that much at both. */
private fun edgeWidth(climate: Boolean, lever: Boolean, arrows: Boolean, left: Boolean, style: GearStyle): Dp {
    val gear = if (!lever) 0.dp else if (style == GearStyle.ALL_GEARS) 150.dp else 76.dp
    val around = if (arrows) (LEVER_ARROW + 8.dp) * 2 else 0.dp
    return maxOf(EDGE_WIDTH, (if (climate) TEMP_WIDTH else 0.dp) + gear + around + if (left) HEADLIGHTS_WIDTH else 0.dp)
}

/**
 * The strip docked at the bottom of the screen by [ClimateOverlay], laid out like a modern car's:
 * driver temperature at the left edge (with the car tell-tales next to it), passenger temperature at
 * the right edge, and a centre that changes ([BarViewPicker] says when). Always black, no card.
 */
@Composable
fun BottomBar(settings: LauncherSettings) {
    val context = LocalContext.current
    var started by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        ClimateSource.start(context)
        started = true
        onDispose { ClimateSource.stop() }
    }
    val hasPlayer = BarView.PLAYER in settings.barViews
    DisposableEffect(context, hasPlayer) {
        if (hasPlayer) MediaSessionSource.start(context)
        onDispose { if (hasPlayer) MediaSessionSource.stop() }
    }
    Box(Modifier.fillMaxSize().background(Color.Black).padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
        // Only then is it known whether the car reports its climate: nothing false shows meanwhile.
        if (started) {
            // Under the phone's screen, the lever of Home's top bar is here. It stays while another app covers Home.
            val phone by remember { combine(PhoneLinkSource.projecting, PhoneLinkSource.shownOnHome) { on, shown -> on && shown } }
                .collectAsStateWithLifecycle(false)
            BarContent(if (phone) PhonePlacement.leverInBar(settings) else settings)
        }
    }
}

@Composable
private fun BoxScope.BarContent(settings: LauncherSettings) {
    val picker = remember { BarViewPicker() }
    var events by remember { mutableIntStateOf(0) }
    fun notice(view: BarView, durationMs: Long) {
        picker.notice(view, durationMs, SystemClock.elapsedRealtime())
        events++
    }
    val signals = rememberBarSignals(settings, ::notice) { views ->
        if (picker.climateChanged(views, SystemClock.elapsedRealtime())) events++ else ClimateOverlay.popUp()
    }
    fun pick() = picker.pick(signals.views, signals.climate.power, SystemClock.elapsedRealtime())
    var view by remember { mutableStateOf(pick().view) }
    val playing = signals.track?.isPlaying == true
    LaunchedEffect(playing) {
        val now = SystemClock.elapsedRealtime()
        if (playing) picker.musicStarted(now) else picker.musicStopped(now)
        events++
    }
    LaunchedEffect(signals.views, signals.climate.power, events) {
        while (true) {
            val pick = pick()
            view = pick.view
            delay((pick.nextChangeMs ?: break) - SystemClock.elapsedRealtime())
        }
    }
    DisposableEffect(view) {
        VolumeOverlay.shownInBar = view == BarView.VOLUME
        onDispose { VolumeOverlay.shownInBar = false }
    }

    val context = LocalContext.current
    val place = settings.leverPlace
    val arrowsAtCentre = settings.barTurnSignals && settings.turnSignalsPlace == TurnSignalsPosition.BOTTOM
    val arrowsWithLever = settings.barTurnSignals && settings.turnSignalsPlace == TurnSignalsPosition.WITH_LEVER && !place.top
    val hasLever = settings.barGearLever && !place.top
    val turnSignals by rememberCarValue(arrowsAtCentre || arrowsWithLever) { ObdSource.signals(context) }
    val obdLever by rememberCarValue(hasLever) { ObdSource.lever(context) }
    val vehicle = rememberVehicleSignals()
    // Every gear at once would leave a narrow bar without its centre.
    val gearStyle = settings.gearStyle.takeUnless { it == GearStyle.ALL_GEARS && LocalConfiguration.current.screenWidthDp < WIDE_BAR_DP } ?: GearStyle.PLATE
    val lever = shownLever(hasLever, vehicle.reverse, obdLever)
    val edge = edgeWidth(signals.hasClimate, hasLever, arrowsWithLever, place.left, gearStyle) + if (arrowsAtCentre) SIGNAL_WIDTH else 0.dp

    Box(
        Modifier
            .matchParentSize()
            // Sees every touch before the buttons do, and leaves it to them unless they have just appeared.
            .pointerInput(picker) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val now = SystemClock.elapsedRealtime()
                        picker.touched(now)
                        if (picker.justChanged(now)) event.changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.centre(edge).clickable(
                interactionSource = null,
                indication = null,
                enabled = signals.views.size > 1,
                onClickLabel = stringResource(R.string.bar_next_view),
            ) {
                picker.next(signals.views, SystemClock.elapsedRealtime())
                events++
            },
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(view, animationSpec = tween(FADE_MS), label = "bar view") {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    when (it) {
                        BarView.CLIMATE -> ClimateControls(signals.climate, signals.climateCommands) { command ->
                            ClimateSource.send(command)
                            // The view stays for the car's answer and the next button, also where it only shows for a while.
                            notice(BarView.CLIMATE, BarViewPicker.CLIMATE_NOTICE_MS)
                        }
                        BarView.CLOCK -> ClockView(settings.timeFormat)
                        BarView.PLAYER -> signals.track?.let { track -> PlayerView(track) }
                        BarView.ROUTE -> signals.route?.let { route -> RouteView(route) }
                        BarView.SPEED -> SpeedView(signals.speed, settings.speedUnit)
                        BarView.WEATHER -> signals.weather?.let { weather -> WeatherView(weather, settings.temperatureUnit) }
                        BarView.VOLUME -> signals.volume.percent?.let { percent ->
                            VolumeView(percent) { steps ->
                                signals.volume.press(steps)
                                notice(BarView.VOLUME, BarViewPicker.VOLUME_NOTICE_MS)
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.align(Alignment.CenterStart), verticalAlignment = Alignment.CenterVertically) {
            if (signals.hasClimate) TempWithBars(signals.climate.leftTemp, signals.climate.power, Modifier.padding(end = 32.dp))
            if (hasLever && place.left) CarSignalsRow(turnSignals, lever, gearStyle, arrowsWithLever, Modifier.padding(end = 12.dp), LEVER_ARROW)
            // One R is enough.
            VehicleIndicators(state = vehicle.copy(reverse = vehicle.reverse && lever == null))
        }
        if (arrowsAtCentre) {
            Row(Modifier.centre(edge, extra = SIGNAL_WIDTH), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                TurnSignal(turnSignals, right = false)
                TurnSignal(turnSignals, right = true)
            }
        }
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            if (hasLever && !place.left) CarSignalsRow(turnSignals, lever, gearStyle, arrowsWithLever, arrowSize = LEVER_ARROW)
            if (signals.hasClimate) TempWithBars(signals.climate.rightTemp, signals.climate.power, Modifier.padding(start = 32.dp))
        }
    }
}

/** Half of the bar; less on a narrow one, so it never runs into what is at the edges, of width [edge]. With [extra] room at each side. */
private fun Modifier.centre(edge: Dp, extra: Dp = 0.dp) = layout { measurable, constraints ->
    val half = minOf(constraints.maxWidth / 2, constraints.maxWidth - 2 * edge.roundToPx()).coerceAtLeast(0)
    val width = (half + 2 * extra.roundToPx()).coerceAtMost(constraints.maxWidth)
    val content = measurable.measure(Constraints.fixed(width, constraints.maxHeight))
    layout(width, content.height) { content.place(0, 0) }
}

/** What the car and the apps say now, as far as the chosen views need it. */
private class BarSignals(
    /** Last reading of the climate; [OFF] before the first one. */
    val climate: ClimateState,
    /** This head unit has a climate service. */
    val hasClimate: Boolean,
    /** What the car accepts; empty while the climate buttons aren't chosen. */
    val climateCommands: Set<String>,
    /** Live track of the head unit's own music; null while the player isn't chosen. */
    val track: NowPlaying?,
    /** The turn being guided; null while the route isn't chosen. */
    val route: BarRoute?,
    val speed: BarSpeed,
    /** Null without a recent report, or while the weather isn't chosen. */
    val weather: BarWeather?,
    val volume: BarVolume,
    /** Chosen views with something to show. */
    val views: Set<BarView>,
)

/**
 * [onNotice]: a chosen view has news worth showing for so many milliseconds. [onClimateChange]: the
 * climate, a chosen view, is not as it was; with the views that can be shown.
 */
@Composable
private fun rememberBarSignals(
    settings: LauncherSettings,
    onNotice: (BarView, Long) -> Unit,
    onClimateChange: (Set<BarView>) -> Unit,
): BarSignals {
    val status by ClimateSource.status.collectAsStateWithLifecycle()
    val ready = status as? ClimateStatus.Ready
    val reading = ready?.state
    var climate by remember { mutableStateOf(reading) }
    val hasClimate = status != ClimateStatus.Unavailable
    val track by remember {
        // Players report every position: only what the view shows counts.
        MediaSessionSource.ownPlaying.map { t -> t?.takeIf { it.title.isNotBlank() } }.distinctUntilChanged(::looksTheSame)
    }.collectAsStateWithLifecycle(null)
    val route = rememberBarRoute(chosen = BarView.ROUTE in settings.barViews)
    val speed = rememberBarSpeed(settings)
    val weather = rememberBarWeather(chosen = BarView.WEATHER in settings.barViews)
    val volume = rememberBarVolume(chosen = BarView.VOLUME in settings.barViews)
    val views = BarViewPicker.showable(settings.barViews) {
        when (it) {
            BarView.CLIMATE -> hasClimate
            BarView.CLOCK -> true
            BarView.PLAYER -> track != null
            BarView.ROUTE -> route != null
            BarView.SPEED -> speed.known
            BarView.WEATHER -> weather != null
            BarView.VOLUME -> volume.percent != null
        }
    }
    LaunchedEffect(reading) {
        // Only real changes: not the first reading after (re)connecting.
        val previous = climate
        climate = reading ?: return@LaunchedEffect
        if (previous != null && previous != reading && BarView.CLIMATE in views) onClimateChange(views)
    }
    NewTurnEffect(route) { onNotice(BarView.ROUTE, BarViewPicker.TURN_NOTICE_MS) }
    NewWarningEffect(weather?.warning) {
        // Home's island announces the same one.
        if (!settings.weatherWarnings || !FloatingIsland.launcherVisible.value) onNotice(BarView.WEATHER, BarViewPicker.WARNING_NOTICE_MS)
    }
    val commands = if (settings.barClimateButtons) ready?.commands.orEmpty() else emptySet()
    return BarSignals(climate ?: OFF, hasClimate, commands, track, route, speed, weather, volume, views)
}

/** What the bar shows before the car has reported any climate state. */
private val OFF = ClimateState(
    power = false, ac = false, auto = false, recirculation = false, dual = false,
    frontDefrost = false, rearDefrost = false, airWindshield = false, airFace = false, airFeet = false,
    fanSpeed = 0, leftTemp = ClimateTemp.Unknown, rightTemp = ClimateTemp.Unknown,
)
