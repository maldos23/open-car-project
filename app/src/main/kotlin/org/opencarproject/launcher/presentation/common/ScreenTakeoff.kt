package org.opencarproject.launcher.presentation.common

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import org.opencarproject.launcher.core.model.SpeedSource
import org.opencarproject.launcher.core.pure.TakeoffMath
import org.opencarproject.launcher.core.pure.TakeoffTrigger
import kotlin.math.sin

/** Whole takeoff, from ignition to landing: short, so the screen is soon usable again. */
private const val DURATION_MS = 3400
private const val DURATION_S = DURATION_MS / 1000f

/** Screen heights flown by the nearest stars during the takeoff. */
private const val FLIGHT_HEIGHTS = 14f
private const val STARS_PER_LAYER = 45

/** Engines along the bottom edge of the screen, as fractions of its width; the middle one is bigger. */
private val ENGINES = listOf(0.22f to 0.7f, 0.5f to 1f, 0.78f to 0.7f)

private val StarColors = listOf(Color.White, Color(0xFF80D8FF), Color(0xFFB388FF))

/**
 * Full-screen takeoff: the launcher itself shakes, shoots up over its engines' fire, leaves
 * hyperspace in view and rises back into place. [flying] is on only while it plays.
 */
@Stable
class ScreenTakeoff {
    var flying by mutableStateOf(false)
        private set
    private val animation = Animatable(0f)

    /** Read it in draw or layer lambdas only: it changes every frame. */
    val progress: Float get() = animation.value

    fun start() {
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

/** Calls [onUltraSpeed] once each time the car reaches [thresholdKmh] (see [TakeoffTrigger]). */
@Composable
fun UltraSpeedEffect(source: SpeedSource, thresholdKmh: Int, onUltraSpeed: () -> Unit) {
    val speed = rememberVehicleSpeed(source)
    val trigger = remember { TakeoffTrigger() }
    val action by rememberUpdatedState(onUltraSpeed)
    LaunchedEffect(speed, thresholdKmh) {
        snapshotFlow { speed.rawKmh }.collect { kmh ->
            if (trigger.update(kmh, thresholdKmh, SystemClock.elapsedRealtime())) action()
        }
    }
}

/** Moves this content with the takeoff; no layer at all while the screen is at rest. */
fun Modifier.takingOff(takeoff: ScreenTakeoff): Modifier = if (!takeoff.flying) this else graphicsLayer {
    val p = takeoff.progress
    val time = p * DURATION_S
    val shake = TakeoffMath.shake(p) * 7.dp.toPx()
    translationX = shake * sin(time * 71f)
    translationY = TakeoffMath.offset(p) * size.height + shake * 0.7f * sin(time * 93f + 1f)
    scaleX = TakeoffMath.scale(p)
    scaleY = scaleX
}

/** Hyperspace, drawn behind the launcher: it shows where the screen is not. */
@Composable
fun TakeoffSpace(takeoff: ScreenTakeoff) {
    if (!takeoff.flying) return
    Canvas(Modifier.fillMaxSize()) {
        val p = takeoff.progress
        withAlpha(TakeoffMath.space(p)) { hyperspace(TakeoffMath.distance(p) * FLIGHT_HEIGHTS, TakeoffMath.warp(p)) }
    }
}

/**
 * Engine fire, drawn over the launcher. Plays the takeoff and calls [onEnd] when it lands. A touch
 * skips it instead of reaching a control that is on the move.
 */
@Composable
fun TakeoffFire(takeoff: ScreenTakeoff, onEnd: () -> Unit) {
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
        if (thrust > 0f) engines(thrust, bottom = size.height * (0.5f + TakeoffMath.offset(p) + TakeoffMath.scale(p) / 2), time = p * DURATION_S)
    }
}

/** Stars falling past in three depths, stretched into streaks by [warp] (0..1). */
private fun DrawScope.hyperspace(travel: Float, warp: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF05061A), Color(0xFF1A0B3D), Color(0xFF070A26))))
    for (layer in 1..3) {
        val depth = layer / 3f
        val length = size.height * (0.01f + 0.45f * warp * depth)
        val span = size.height + length
        for (i in 0 until STARS_PER_LAYER) {
            val x = size.width * hash(i, layer * 17)
            val tip = (hash(i, layer * 29) * span + travel * depth * size.height) % span
            drawLine(
                StarColors[i % StarColors.size].copy(alpha = 0.2f + 0.6f * depth),
                Offset(x, tip - length),
                Offset(x, tip),
                strokeWidth = (0.6f + 2f * depth).dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/** Fire under the [bottom] edge of the screen; before lifting, its glow already lights that edge. */
private fun DrawScope.engines(thrust: Float, bottom: Float, time: Float) {
    val glow = size.height * 0.45f * thrust
    drawRect(
        Brush.verticalGradient(
            listOf(Color.Transparent, Color(0xFFFF6D00).copy(alpha = 0.55f * thrust), Color.Transparent),
            startY = bottom - glow,
            endY = bottom + glow,
        ),
        topLeft = Offset(0f, bottom - glow),
        size = Size(size.width, glow * 2),
    )
    ENGINES.forEachIndexed { i, (at, power) ->
        val flicker = 0.88f + 0.12f * sin(time * 40f + i * 2f)
        val x = size.width * at
        val half = size.width * 0.07f * power
        // Starts above the edge so the fire is already visible while the screen is still in place.
        val top = bottom - size.height * 0.1f * thrust * flicker
        val length = size.height * 0.75f * power * thrust * flicker
        flame(x, top, half, length, listOf(Color(0x00FF3D00), Color(0xE6FF6D00), Color(0x00FF3D00)))
        flame(x, top, half * 0.5f, length * 0.65f, listOf(Color(0x00FFC107), Color(0xFFFFF3C4), Color(0x00FFC107)))
    }
}

private fun DrawScope.flame(x: Float, top: Float, half: Float, length: Float, colors: List<Color>) {
    if (length <= 0f) return
    val path = Path().apply {
        moveTo(x, top)
        cubicTo(x + half * 1.4f, top + length * 0.2f, x + half * 0.7f, top + length * 0.6f, x, top + length)
        cubicTo(x - half * 0.7f, top + length * 0.6f, x - half * 1.4f, top + length * 0.2f, x, top)
        close()
    }
    drawPath(path, Brush.verticalGradient(0f to colors[0], 0.2f to colors[1], 1f to colors[2], startY = top, endY = top + length))
}
