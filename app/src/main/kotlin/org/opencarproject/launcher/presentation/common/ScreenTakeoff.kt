package org.opencarproject.launcher.presentation.common

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.opencarproject.launcher.core.model.SpeedSource
import org.opencarproject.launcher.core.pure.SpeedUnits
import org.opencarproject.launcher.core.pure.TakeoffMath
import org.opencarproject.launcher.core.pure.TakeoffTrigger
import kotlin.math.roundToInt
import kotlin.math.sin

/** Whole takeoff, from ignition to landing; the speed stays readable for about three seconds. */
private const val DURATION_MS = 5200
private const val DURATION_S = DURATION_MS / 1000f

/** Screen heights flown by the nearest stars during the takeoff. */
private const val FLIGHT_HEIGHTS = 16f
private const val STARS_PER_LAYER = 24

private val SpaceTop = Color(0xFF020306)
private val SpaceBottom = Color(0xFF0A0E16)
private val EngineLight = Color(0xFFFFE2C2)

/**
 * Full-screen takeoff: the launcher itself shakes, shoots up, leaves the speed in big numbers
 * among the stars and rises back into place. [flying] is on only while it plays.
 */
@Stable
class ScreenTakeoff {
    var flying by mutableStateOf(false)
        private set
    private val animation = Animatable(0f)

    /** Read it in draw or layer lambdas only: it changes every frame. */
    val progress: Float get() = animation.value

    /** Speed reported by the car (km/h). */
    internal var carKmh by mutableFloatStateOf(0f)
    private var demoKmh by mutableStateOf<Int?>(null)

    /** Speed to show: the car's, or a climb to the demo speed. */
    val kmh: Float get() = demoKmh?.let { it * TakeoffMath.demoSpeed(progress) } ?: carKmh

    /** True while it plays from the settings' test button. */
    val isDemo: Boolean get() = flying && demoKmh != null

    /** [demoKmh] simulates reaching that speed, to try it with the car parked. */
    fun start(demoKmh: Int? = null) {
        if (flying) return
        this.demoKmh = demoKmh
        flying = true
    }

    /** Puts the screen back in place at once. */
    fun stop() {
        flying = false
    }

    internal suspend fun play() {
        animation.snapTo(0f)
        animation.animateTo(1f, tween(DURATION_MS, easing = LinearEasing))
    }
}

/** Feeds the car's speed to [takeoff] and calls [onUltraSpeed] once each time it reaches [thresholdKmh] (see [TakeoffTrigger]). */
@Composable
fun UltraSpeedEffect(takeoff: ScreenTakeoff, source: SpeedSource, thresholdKmh: Int, onUltraSpeed: () -> Unit) {
    val speed = rememberVehicleSpeed(source)
    val trigger = remember { TakeoffTrigger() }
    val action by rememberUpdatedState(onUltraSpeed)
    LaunchedEffect(takeoff, speed, thresholdKmh) {
        snapshotFlow { speed.rawKmh }.collect { kmh ->
            takeoff.carKmh = kmh
            if (trigger.update(kmh, thresholdKmh, SystemClock.elapsedRealtime())) action()
        }
    }
}

/** Moves this content with the takeoff; no layer at all while the screen is at rest. */
fun Modifier.takingOff(takeoff: ScreenTakeoff): Modifier = if (!takeoff.flying) this else graphicsLayer {
    val p = takeoff.progress
    val time = p * DURATION_S
    val shake = TakeoffMath.shake(p) * 3.dp.toPx()
    translationX = shake * sin(time * 71f)
    translationY = TakeoffMath.offset(p) * size.height + shake * 0.7f * sin(time * 93f + 1f)
    scaleX = TakeoffMath.scale(p)
    scaleY = scaleX
}

/** Space and the speed in big numbers, drawn behind the launcher: they show where the screen is not. */
@Composable
fun TakeoffSpace(takeoff: ScreenTakeoff, mph: Boolean) {
    if (!takeoff.flying) return
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val p = takeoff.progress
            withAlpha(TakeoffMath.space(p)) { stars(TakeoffMath.distance(p) * FLIGHT_HEIGHTS, TakeoffMath.warp(p)) }
        }
        // Sized by the screen, not the font scale: three digits always fit.
        val numberSize = with(LocalDensity.current) { minOf(maxHeight * 0.5f, maxWidth * 0.4f).toSp() }
        val shown by remember(takeoff, mph) { derivedStateOf { SpeedUnits.display(takeoff.kmh, mph).roundToInt() } }
        Column(
            Modifier.graphicsLayer { alpha = TakeoffMath.readout(takeoff.progress) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "$shown",
                color = Color.White,
                fontSize = numberSize,
                lineHeight = numberSize,
                fontWeight = FontWeight.Light,
                // Digits of equal width: the number doesn't jitter while it changes.
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
            Text(SpeedUnits.label(mph), color = Color.White.copy(alpha = 0.7f), fontSize = numberSize * 0.14f, lineHeight = numberSize * 0.18f)
        }
    }
}

/**
 * Engine light, drawn over the launcher. Plays the takeoff and calls [onEnd] when it lands. A touch
 * skips it instead of reaching a control that is on the move.
 */
@Composable
fun TakeoffLight(takeoff: ScreenTakeoff, onEnd: () -> Unit) {
    if (!takeoff.flying) return
    val end by rememberUpdatedState(onEnd)
    LaunchedEffect(takeoff) {
        takeoff.play()
        end()
    }
    Canvas(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown().consume()
                end()
            }
        },
    ) {
        val p = takeoff.progress
        val thrust = TakeoffMath.thrust(p)
        if (thrust > 0f) engineLight(thrust, bottom = size.height * (0.5f + TakeoffMath.offset(p) + TakeoffMath.scale(p) / 2), time = p * DURATION_S)
    }
}

/** Thin white stars falling past in three depths, stretched into fading trails by [warp] (0..1). */
private fun DrawScope.stars(travel: Float, warp: Float) {
    drawRect(Brush.verticalGradient(listOf(SpaceTop, SpaceBottom)))
    for (layer in 1..3) {
        val depth = layer / 3f
        val length = size.height * (0.004f + 0.4f * warp * depth)
        val span = size.height + length
        val color = Color.White.copy(alpha = 0.1f + 0.35f * depth)
        for (i in 0 until STARS_PER_LAYER) {
            val x = size.width * hash(i, layer * 17)
            val tip = (hash(i, layer * 29) * span + travel * depth * size.height) % span
            drawLine(
                Brush.verticalGradient(listOf(Color.Transparent, color), startY = tip - length, endY = tip),
                Offset(x, tip - length),
                Offset(x, tip),
                strokeWidth = (0.5f + 0.9f * depth).dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Soft engine light on the [bottom] edge of the screen, trailing below it once it lifts. */
private fun DrawScope.engineLight(thrust: Float, bottom: Float, time: Float) {
    val power = thrust * (0.94f + 0.06f * sin(time * 37f))
    val radius = size.width * 0.5f
    // A circle squashed into a wide, low ellipse of light.
    scale(1f, 0.5f * power, pivot = Offset(center.x, bottom)) {
        drawCircle(
            Brush.radialGradient(
                0f to EngineLight.copy(alpha = 0.9f * power),
                0.25f to EngineLight.copy(alpha = 0.35f * power),
                1f to Color.Transparent,
                center = Offset(center.x, bottom),
                radius = radius,
            ),
            radius = radius,
            center = Offset(center.x, bottom),
        )
    }
}
