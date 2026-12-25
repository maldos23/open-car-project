package org.opencarproject.launcher.presentation.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.SpeedDialStyle
import org.opencarproject.launcher.core.pure.DialMath
import org.opencarproject.launcher.core.pure.PixelFont
import org.opencarproject.launcher.core.pure.SevenSegment
import org.opencarproject.launcher.core.pure.SpeedUnits
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Gauges are designed on a grid this tall; everything scales from it. */
private const val DesignHeight = 64f

/** Design width of each gauge, or `null` for the styles drawn in [SpeedScene]'s file. */
internal fun gaugeWidth(style: SpeedDialStyle): Float? = when (style) {
    SpeedDialStyle.CIRCLE, SpeedDialStyle.INLINE -> null
    SpeedDialStyle.PIXEL_TACH, SpeedDialStyle.MINIMAL_ARC, SpeedDialStyle.MINIMAL_NEEDLE, SpeedDialStyle.MINIMAL_DOTS,
    SpeedDialStyle.CLASSIC_TACH, SpeedDialStyle.SPORT_TACH, SpeedDialStyle.NEON, SpeedDialStyle.VINTAGE,
    -> 64f
    SpeedDialStyle.MINIMAL_NUMBER -> 84f
    SpeedDialStyle.PIXEL_DIGITS, SpeedDialStyle.PIXEL_HANDHELD -> 92f
    SpeedDialStyle.PIXEL_HEARTS, SpeedDialStyle.ODOMETER -> 100f
    SpeedDialStyle.MINIMAL_LINE -> 108f
    SpeedDialStyle.SEVEN_SEGMENT -> 112f
    SpeedDialStyle.PIXEL_STAIRS, SpeedDialStyle.HUD -> 114f
    SpeedDialStyle.SHIFT_LIGHTS -> 122f
    SpeedDialStyle.RISING_TACH, SpeedDialStyle.TERMINAL -> 124f
}

/** Rectangular gauges need room at the scene's rounded end, which would clip their corners. */
internal fun isBoxyGauge(style: SpeedDialStyle): Boolean = (gaugeWidth(style) ?: 0f) > DesignHeight

/**
 * Speedometer drawn entirely on a Canvas in one of the gauge styles. The scale's red zone starts at
 * [rocketKmh]; past it the accents turn to ember with [fire] (0..1). The speed is only read while
 * drawing, so a change redraws without recomposing, and nothing animates while it stays still.
 *
 * [ink] colors the one style without a plate of its own, so it stays readable on what is behind.
 */
@Composable
internal fun SpeedGauge(
    style: SpeedDialStyle,
    kmh: () -> Float,
    mph: Boolean,
    rocketKmh: Int,
    fire: () -> Float,
    needsGps: Boolean,
    ink: Color,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val width = gaugeWidth(style) ?: return
    val shown by remember(kmh, mph) { derivedStateOf { SpeedUnits.display(kmh(), mph).roundToInt() } }
    val gps = stringResource(R.string.speed_needs_gps)
    val description = if (needsGps) gps else stringResource(R.string.speed_value, shown, SpeedUnits.label(mph))
    GaugeCanvas(
        style = style,
        kmh = kmh,
        mph = mph,
        rocketKmh = rocketKmh,
        fire = fire,
        notice = gps.takeIf { needsGps },
        ink = ink,
        modifier = modifier
            .size(width = height * (width / DesignHeight), height = height)
            .semantics { contentDescription = description },
    )
}

/** Still preview of a speedometer style for the settings catalog. */
@Composable
fun SpeedDialThumbnail(style: SpeedDialStyle, mph: Boolean, rocketKmh: Int, ink: Color, modifier: Modifier = Modifier) {
    // Most of the way to the red zone: enough of the scale is lit to tell the styles apart.
    val kmh = remember(rocketKmh) { { rocketKmh * 0.8f } }
    // The card already names the style: the sample speed is not worth reading aloud.
    Box(modifier.clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        if (gaugeWidth(style) == null) {
            SpeedReadout(style, kmh, mph, rocketKmh, onFire = false, time = { 0f }, needsGps = false, modifier = Modifier)
        } else {
            GaugeCanvas(style, kmh, mph, rocketKmh, fire = { 0f }, notice = null, ink = ink, modifier = Modifier.fillMaxSize(0.88f))
        }
    }
}

@Composable
private fun GaugeCanvas(
    style: SpeedDialStyle,
    kmh: () -> Float,
    mph: Boolean,
    rocketKmh: Int,
    fire: () -> Float,
    notice: String?,
    ink: Color,
    modifier: Modifier,
) {
    val measurer = rememberTextMeasurer(cacheSize = 16)
    Canvas(modifier) {
        val width = gaugeWidth(style) ?: return@Canvas
        val u = min(size.height / DesignHeight, size.width / width)
        val redline = SpeedUnits.display(rocketKmh.toFloat(), mph)
        val end = DialMath.scaleEnd(redline)
        val value = if (notice != null) 0f else SpeedUnits.display(kmh(), mph)
        // Whole pixels, so the pixel styles have no blurry seams.
        translate(((size.width - width * u) / 2).roundToInt().toFloat(), ((size.height - DesignHeight * u) / 2).roundToInt().toFloat()) {
            GaugePen(
                scope = this,
                measurer = measurer,
                u = u,
                width = width,
                text = notice ?: "${value.roundToInt()}",
                notice = notice != null,
                // The notice replaces the whole reading, unit included.
                unit = if (notice != null) "" else SpeedUnits.label(mph),
                value = value,
                fraction = DialMath.fraction(value, end),
                redline = DialMath.fraction(redline, end),
                heat = fire(),
                ink = ink,
            ).draw(style)
        }
    }
}

private val Plate = Color(0xB3000000)
private val Dim = Color(0x40FFFFFF)
private val Ember = Color(0xFFFF6D00)
private val Red = Color(0xFFFF3B30)
private val Amber = Color(0xFFFFC107)
private val Green = Color(0xFF4CD964)

/** Round gauges sweep 270° and leave the bottom open. */
private const val SweepStart = 135f
private const val Sweep = 270f

/** One frame of a gauge: what to show plus drawing helpers in design units. */
private class GaugePen(
    private val scope: DrawScope,
    private val measurer: TextMeasurer,
    private val u: Float,
    private val width: Float,
    private val text: String,
    private val notice: Boolean,
    private val unit: String,
    private val value: Float,
    private val fraction: Float,
    private val redline: Float,
    private val heat: Float,
    private val ink: Color,
) {
    private val cx = width / 2
    private val cy = DesignHeight / 2

    fun draw(style: SpeedDialStyle) = when (style) {
        SpeedDialStyle.CIRCLE, SpeedDialStyle.INLINE -> Unit
        SpeedDialStyle.PIXEL_DIGITS -> pixelDigits()
        SpeedDialStyle.PIXEL_TACH -> pixelTach()
        SpeedDialStyle.PIXEL_STAIRS -> pixelStairs()
        SpeedDialStyle.PIXEL_HEARTS -> pixelHearts()
        SpeedDialStyle.PIXEL_HANDHELD -> pixelHandheld()
        SpeedDialStyle.MINIMAL_NUMBER -> minimalNumber()
        SpeedDialStyle.MINIMAL_ARC -> minimalArc()
        SpeedDialStyle.MINIMAL_NEEDLE -> minimalNeedle()
        SpeedDialStyle.MINIMAL_LINE -> minimalLine()
        SpeedDialStyle.MINIMAL_DOTS -> minimalDots()
        SpeedDialStyle.CLASSIC_TACH -> classicTach()
        SpeedDialStyle.SPORT_TACH -> sportTach()
        SpeedDialStyle.SHIFT_LIGHTS -> shiftLights()
        SpeedDialStyle.RISING_TACH -> risingTach()
        SpeedDialStyle.SEVEN_SEGMENT -> sevenSegment()
        SpeedDialStyle.NEON -> neon()
        SpeedDialStyle.HUD -> hud()
        SpeedDialStyle.VINTAGE -> vintage()
        SpeedDialStyle.ODOMETER -> odometer()
        SpeedDialStyle.TERMINAL -> terminal()
    }

    // ---- Pixel art ----

    private fun pixelDigits() {
        pixelPlate(Color(0xE6101018), hot(Color.White))
        pixelText(PixelFont.LARGE, text, cx, 9f, 4f, hot(Color.White))
        pixelText(PixelFont.SMALL, unit.uppercase(), cx, 44f, 2f, Color(0xFF9FA8DA))
    }

    private fun pixelTach() {
        val cell = px(3f)
        val cells = (DesignHeight * u / cell).toInt()
        val origin = ((DesignHeight * u - cells * cell) / 2).roundToInt().toFloat()
        val mid = (cells - 1) / 2f
        for (y in 0 until cells) for (x in 0 until cells) {
            val d = hypot(x - mid, y - mid)
            if (d > mid + 0.35f) continue
            val angle = (atan2(y - mid, x - mid) * 180 / PI.toFloat() - SweepStart + 720f) % 360f
            val at = angle / Sweep
            val color = when {
                d < mid - 2.1f || at > 1f -> Color(0xE6101018)
                at <= fraction && fraction > 0f -> if (at >= redline) Red else hot(Color(0xFF40E0D0))
                at >= redline -> Color(0xFF5E1F22)
                else -> Color(0xFF3A3A4A)
            }
            scope.drawRect(color, Offset(origin + x * cell, origin + y * cell), Size(cell, cell))
        }
        pixelText(PixelFont.LARGE, text, cx, 22f, 2f, Color.White)
        pixelText(PixelFont.SMALL, unit.uppercase(), cx, 41f, 1.4f, Color(0xFFB0BEC5))
    }

    private fun pixelStairs() {
        pixelPlate(Color(0xE6101018), null)
        val count = 9
        val lit = DialMath.litSegments(fraction, count)
        for (i in 0 until count) {
            val at = i / (count - 1f)
            val h = 8f + i * 4.5f
            val base = when {
                at >= redline -> Red
                at >= redline * 0.65f -> Amber
                else -> Green
            }
            pixelRect(8f + i * 6f, 54f - h, 4f, h, if (i < lit) hot(base) else Color(0xFF33333F))
        }
        pixelText(PixelFont.LARGE, text, 86f, 16f, 2.5f, Color.White)
        pixelText(PixelFont.SMALL, unit.uppercase(), 86f, 41f, 1.6f, Color(0xFFB0BEC5))
    }

    private fun pixelHearts() {
        pixelPlate(Color(0xE6101018), null)
        pixelText(PixelFont.LARGE, text, cx, 8f, 3.4f, Color.White)
        val halves = DialMath.litSegments(fraction, 10)
        val cell = px(2f)
        val heart = PixelFont.HEART
        for (i in 0 until 5) {
            val left = (at(9f + i * 17f)).roundToInt()
            for (y in 0 until heart.height) for (x in 0 until heart.width) {
                heart.at(x, y) ?: continue
                val full = halves >= i * 2 + if (x > heart.width / 2) 2 else 1
                val shine = full && x == 1 && y == 1
                val color = if (shine) Color.White else if (full) hot(Color(0xFFFF4D6D)) else Color(0xFF3A3A4A)
                scope.drawRect(color, Offset(left + x * cell, at(41f).roundToInt() + y * cell), Size(cell, cell))
            }
        }
    }

    private fun pixelHandheld() {
        val dark = Color(0xFF0F380F)
        pixelPlate(Color(0xFF9BBC0F), dark)
        pixelText(PixelFont.LARGE, text, cx, 9f, 4f, dark)
        val count = 12
        val lit = DialMath.litSegments(fraction, count)
        for (i in 0 until count) pixelRect(10f + i * 6f, 44f, 4f, 10f, if (i < lit) dark else Color(0xFF7F9E0C))
    }

    // ---- Minimalist ----

    private fun minimalNumber() {
        // No plate: a soft halo of the opposite tone keeps it readable on any wallpaper.
        val halo = if (ink.luminance() > 0.5f) Color(0x99000000) else Color(0x99FFFFFF)
        label(text, cx, cy, if (notice) 30f else 46f, hot(ink), FontWeight.Medium, shadow = Shadow(halo, Offset(0f, u), 6f * u))
    }

    private fun minimalArc() {
        disc(Plate)
        arc(28f, 0f, 1f, Dim, 3f, StrokeCap.Round)
        if (fraction > 0f) arc(28f, 0f, fraction, hot(Color.White), 3f, StrokeCap.Round)
        label(text, cx, 31f, 23f, Color.White, FontWeight.Bold)
        label(unit, cx, 52f, 9f, Color.White.copy(alpha = 0.85f), FontWeight.Medium)
    }

    private fun minimalNeedle() {
        disc(Plate)
        for (i in 0..8) radial(cx, 38f, 25f, 28f, 180f + i * 22.5f, if (i / 8f >= redline) Red else Color.White.copy(alpha = 0.6f), 1.5f)
        radial(cx, 38f, 0f, 24f, 180f + 180f * fraction, hot(Color.White), 2.5f)
        disc(hot(Color.White), 3f, cx, 38f)
        label(text, cx, 51f, 16f, Color.White, FontWeight.Bold)
    }

    private fun minimalLine() {
        box(0f, 0f, width, DesignHeight, Plate, 14f)
        label(text, 40f, 27f, 33f, Color.White, FontWeight.Medium)
        label(unit, 86f, 32f, 12f, Color.White.copy(alpha = 0.85f), FontWeight.Medium)
        line(14f, 52f, 94f, 52f, Dim, 3f, StrokeCap.Round)
        if (fraction > 0f) line(14f, 52f, 14f + 80f * fraction, 52f, hot(Color.White), 3f, StrokeCap.Round)
        disc(Red, 2.5f, 14f + 80f * redline, 52f)
    }

    private fun minimalDots() {
        disc(Plate)
        val count = 20
        val lit = DialMath.litSegments(fraction, count)
        for (i in 0 until count) {
            val at = i / (count - 1f)
            val a = angle(at)
            val color = if (at >= redline) Red else hot(Color.White)
            disc(if (i < lit) color else color.copy(alpha = 0.28f), if (i < lit) 2.2f else 1.6f, cx + 27f * cos(a), cy + 27f * sin(a))
        }
        label(text, cx, cy, 22f, Color.White, FontWeight.Bold)
    }

    // ---- Tachometers ----

    private fun classicTach() {
        scope.drawCircle(Brush.linearGradient(listOf(Color(0xFFF5F5F5), Color(0xFF757575), Color(0xFFE0E0E0)), p(8f, 4f), p(56f, 60f)), 32f * u, p(cx, cy))
        disc(Color(0xFF15171C), 29f)
        arc(25.5f, redline, 1f, Red, 3f)
        for (i in 0..12) {
            val major = i % 2 == 0
            radial(cx, cy, if (major) 20f else 23.5f, 27f, SweepStart + Sweep * i / 12f, Color.White, if (major) 1.8f else 1f)
        }
        label(text, cx, 51f, 12.5f, Color.White, FontWeight.Bold)
        radial(cx, cy, -6f, 23f, SweepStart + Sweep * fraction, hot(Red), 2.4f)
        disc(Color(0xFFBDBDBD), 4f)
        disc(Color(0xFF424242), 2f)
    }

    private fun sportTach() {
        disc(Color(0xE60C0D11))
        val count = 27
        val lit = DialMath.litSegments(fraction, count)
        for (i in 0 until count) {
            val from = i / count.toFloat()
            val base = when {
                from >= redline -> Red
                from >= redline * 0.65f -> Amber
                else -> Green
            }
            arc(26.5f, from, from + 0.026f, if (i < lit) hot(base) else base.copy(alpha = 0.2f), 7f)
        }
        label(text, cx - 0.5f, 31f, 22f, Color.White, FontWeight.Black, italic = true)
        label(unit, cx, 51f, 8.5f, Color.White.copy(alpha = 0.85f), FontWeight.Bold, italic = true)
    }

    private fun shiftLights() {
        box(0f, 0f, width, DesignHeight, Color(0xE60C0D11), 12f)
        val count = 10
        val lit = DialMath.litSegments(fraction, count)
        for (i in 0 until count) {
            val at = i / (count - 1f)
            val color = when {
                at >= redline -> Red
                at >= redline * 0.55f -> Amber
                else -> Green
            }
            val x = 16f + i * 10f
            if (i < lit) disc(color.copy(alpha = 0.3f), 5.5f, x, 13f)
            disc(if (i < lit) color else Color(0xFF2B2D34), 3.6f, x, 13f)
        }
        label(text, 45f, 41f, 34f, hot(Color.White), FontWeight.Black)
        label(unit, 98f, 46f, 13f, Color.White.copy(alpha = 0.85f), FontWeight.Bold)
    }

    private fun risingTach() {
        box(0f, 0f, width, DesignHeight, Color(0xE6061018), 10f)
        val count = 18
        val lit = DialMath.litSegments(fraction, count)
        for (i in 0 until count) {
            val at = i / (count - 1f)
            val h = 7f + 43f * at * at
            val base = if (at >= redline) Red else Color(0xFF29D3FF)
            box(9f + i * 6f, 57f - h, 4f, h, if (i < lit) hot(base) else base.copy(alpha = 0.2f), 1f)
        }
        label(text, 33f, 20f, 27f, Color(0xFFE8FBFF), FontWeight.Black)
        label(unit, 69f, 16f, 10f, Color(0xFFB3EEFF), FontWeight.Bold)
    }

    // ---- Other looks ----

    private fun sevenSegment() {
        box(0f, 0f, width, DesignHeight, Color(0xF2140405), 8f)
        val on = hot(Color(0xFFFF2D2D))
        val padded = text.takeLast(3).padStart(3)
        padded.forEachIndexed { i, char ->
            val x = 10f + i * 23f
            segments(x, 12f, SevenSegment.ALL, Color(0xFF3A0D0F))
            segments(x, 12f, SevenSegment.segments(char), on)
        }
        label(unit, 94f, 46f, 11f, on, FontWeight.Bold)
    }

    /** One seven-segment digit of 17 x 40 units at ([x], [y]). */
    private fun segments(x: Float, y: Float, lit: String, color: Color) {
        val w = 17f
        val h = 20f
        val t = 4f
        // Slightly shorter than the digit, so neighbours don't touch.
        val e = 2.6f
        for (s in lit) when (s) {
            'a' -> line(x + e, y, x + w - e, y, color, t)
            'b' -> line(x + w, y + e, x + w, y + h - e, color, t)
            'c' -> line(x + w, y + h + e, x + w, y + 2 * h - e, color, t)
            'd' -> line(x + e, y + 2 * h, x + w - e, y + 2 * h, color, t)
            'e' -> line(x, y + h + e, x, y + 2 * h - e, color, t)
            'f' -> line(x, y + e, x, y + h - e, color, t)
            'g' -> line(x + e, y + h, x + w - e, y + h, color, t)
        }
    }

    private fun neon() {
        val pink = hot(Color(0xFFFF2BD6))
        val cyan = Color(0xFF21F3FF)
        disc(Color(0xF20A0618))
        for ((w, a) in listOf(9f to 0.15f, 5.5f to 0.25f, 2f to 1f)) {
            arc(26f, 0f, 1f, cyan.copy(alpha = a * 0.35f), w, StrokeCap.Round)
            if (fraction > 0f) arc(26f, 0f, fraction, pink.copy(alpha = a), w, StrokeCap.Round)
        }
        label(text, cx, 31f, 22f, Color(0xFFE6FEFF), FontWeight.Bold, shadow = Shadow(cyan, Offset.Zero, 8f * u))
        label(unit, cx, 51f, 9f, cyan, FontWeight.Bold)
    }

    private fun hud() {
        box(0f, 0f, width, DesignHeight, Color(0xE6001408), 4f)
        val g = hot(Color(0xFF39FF88))
        for ((x, sx) in listOf(3f to 1f, width - 3f to -1f)) for ((y, sy) in listOf(3f to 1f, 61f to -1f)) {
            line(x, y, x + sx * 9f, y, g, 1.6f)
            line(x, y, x, y + sy * 9f, g, 1.6f)
        }
        label(text, 44f, 25f, 32f, g, FontWeight.Medium, FontFamily.Monospace)
        label(unit, 90f, 30f, 11f, g, FontWeight.Medium, FontFamily.Monospace)
        val left = 14f
        val span = width - 2 * left
        for (i in 0..12) line(left + span * i / 12f, 57f, left + span * i / 12f, if (i % 3 == 0) 51f else 54f, if (i / 12f >= redline) Red else g, 1.2f)
        val x = left + span * fraction
        val caret = Path().apply {
            moveTo(at(x), at(50f))
            lineTo(at(x - 4f), at(43f))
            lineTo(at(x + 4f), at(43f))
            close()
        }
        scope.drawPath(caret, g)
    }

    private fun vintage() {
        val brown = Color(0xFF3E2723)
        scope.drawCircle(Brush.linearGradient(listOf(Color(0xFFF3D9A0), Color(0xFF8D6A2F), Color(0xFFE2C27C)), p(8f, 4f), p(56f, 60f)), 32f * u, p(cx, cy))
        disc(Color(0xFFF7ECD2), 28.5f)
        for (i in 0..12) {
            val major = i % 3 == 0
            val color = if (i / 12f >= redline) Color(0xFFB71C1C) else brown
            radial(cx, cy, if (major) 20f else 23f, 26.5f, SweepStart + Sweep * i / 12f, color, if (major) 1.8f else 0.9f)
        }
        label(text, cx, 50.5f, 12.5f, brown, FontWeight.Bold, FontFamily.Serif)
        radial(cx, cy, -7f, 22f, SweepStart + Sweep * fraction, hot(Color(0xFFB71C1C)), 1.8f)
        disc(Color(0xFF8D6A2F), 3.5f)
    }

    private fun odometer() {
        box(0f, 0f, width, DesignHeight, Color(0xFF26282D), 10f)
        for (i in 0 until 3) {
            val left = 8f + i * 29f
            val units = i == 2
            val face = if (units) Color(0xFFF2F2EE) else Color(0xFF0B0B0D)
            val color = if (units) hot(Color(0xFFC62828)) else Color(0xFFF2F2EE)
            box(left, 7f, 26f, 50f, face, 3f)
            scope.clipRect(at(left), at(7f), at(left + 26f), at(57f)) {
                if (notice) {
                    label(text.getOrNull(i)?.toString().orEmpty(), left + 13f, cy, 30f, color, FontWeight.Bold)
                } else {
                    val position = DialMath.drum(value.coerceAtMost(999f), listOf(100, 10, 1)[i])
                    val digit = position.toInt()
                    val roll = position - digit
                    label("${digit % 10}", left + 13f, cy - roll * 40f, 34f, color, FontWeight.Bold)
                    if (roll > 0f) label("${(digit + 1) % 10}", left + 13f, cy + (1f - roll) * 40f, 34f, color, FontWeight.Bold)
                }
            }
            // Darker top and bottom: the drum curves away.
            scope.drawRect(
                Brush.verticalGradient(0f to Color(0xB3000000), 0.3f to Color.Transparent, 0.7f to Color.Transparent, 1f to Color(0xB3000000), startY = at(7f), endY = at(57f)),
                p(left, 7f),
                Size(at(26f), at(50f)),
            )
        }
    }

    private fun terminal() {
        box(0f, 0f, width, DesignHeight, Color(0xF20D1117), 8f)
        val green = hot(Color(0xFF7EE787))
        label(">", 14f, 22f, 22f, Color(0xFF8B949E), FontWeight.Bold, FontFamily.Monospace)
        label(text, 50f, 22f, 28f, green, FontWeight.Bold, FontFamily.Monospace)
        label(unit, 98f, 26f, 13f, Color(0xFFC9D1D9), FontWeight.Medium, FontFamily.Monospace)
        val count = 10
        val lit = DialMath.litSegments(fraction, count)
        label("[" + "#".repeat(lit) + "-".repeat(count - lit) + "]", cx, 48f, 14f, green, FontWeight.Bold, FontFamily.Monospace)
    }

    // ---- Helpers (design units) ----

    private fun at(v: Float) = v * u
    private fun p(x: Float, y: Float) = Offset(x * u, y * u)
    private fun px(v: Float) = (v * u).roundToInt().coerceAtLeast(1).toFloat()
    private fun hot(color: Color) = if (heat > 0f) lerp(color, Ember, heat) else color
    private fun angle(at: Float) = (SweepStart + Sweep * at) * (PI / 180).toFloat()

    private fun disc(color: Color, radius: Float = 32f, x: Float = cx, y: Float = cy) = scope.drawCircle(color, at(radius), p(x, y))

    private fun box(x: Float, y: Float, w: Float, h: Float, color: Color, corner: Float) =
        scope.drawRoundRect(color, p(x, y), Size(at(w), at(h)), CornerRadius(at(corner)))

    private fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, stroke: Float, cap: StrokeCap = StrokeCap.Butt) =
        scope.drawLine(color, p(x1, y1), p(x2, y2), at(stroke), cap)

    /** Line along a radius of the circle at ([x], [y]), from distance [from] to [to]. */
    private fun radial(x: Float, y: Float, from: Float, to: Float, degrees: Float, color: Color, stroke: Float) {
        val a = degrees * (PI / 180).toFloat()
        line(x + from * cos(a), y + from * sin(a), x + to * cos(a), y + to * sin(a), color, stroke, StrokeCap.Round)
    }

    /** Arc between two positions (0..1) of the gauge scale. */
    private fun arc(radius: Float, from: Float, to: Float, color: Color, stroke: Float, cap: StrokeCap = StrokeCap.Butt) =
        scope.drawArc(color, SweepStart + Sweep * from, Sweep * (to - from), false, p(cx - radius, cy - radius), Size(at(radius * 2), at(radius * 2)), style = Stroke(at(stroke), cap = cap))

    /** Text centered at ([x], [y]). Sized from the gauge, not from the system font scale, so it always fits. */
    private fun label(
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Color,
        weight: FontWeight,
        family: FontFamily = FontFamily.Default,
        italic: Boolean = false,
        shadow: Shadow? = null,
    ) {
        if (text.isEmpty()) return
        val style = TextStyle(
            fontSize = with(scope) { at(size).toSp() },
            fontWeight = weight,
            fontFamily = family,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        )
        val layout = measurer.measure(text, style, softWrap = false, maxLines = 1)
        with(scope) { drawText(layout, color, Offset(at(x) - layout.size.width / 2f, at(y) - layout.size.height / 2f), shadow = shadow) }
    }

    /** Bitmap text centered at [x] with its top at [y]; [cell] is the size of one font pixel. */
    private fun pixelText(font: PixelFont, text: String, x: Float, y: Float, cell: Float, color: Color) {
        val c = px(cell)
        if (!font.supports(text)) {
            label(text, x, y + font.glyphHeight * cell / 2, font.glyphHeight * cell, color, FontWeight.Bold, FontFamily.Monospace)
            return
        }
        val left = (at(x) - font.width(text) * c / 2).roundToInt()
        val top = at(y).roundToInt()
        font.forEachPixel(text) { px, py -> scope.drawRect(color, Offset(left + px * c, top + py * c), Size(c, c)) }
    }

    private fun pixelRect(x: Float, y: Float, w: Float, h: Float, color: Color) {
        val left = at(x).roundToInt()
        val top = at(y).roundToInt()
        scope.drawRect(color, Offset(left.toFloat(), top.toFloat()), Size((at(x + w).roundToInt() - left).toFloat(), (at(y + h).roundToInt() - top).toFloat()))
    }

    /** Full-size plate with notched pixel corners and an optional one-pixel [border]. */
    private fun pixelPlate(color: Color, border: Color?) {
        val c = 3f
        val edge = border ?: color
        pixelRect(c, 0f, width - 2 * c, c, edge)
        pixelRect(c, DesignHeight - c, width - 2 * c, c, edge)
        pixelRect(0f, c, c, DesignHeight - 2 * c, edge)
        pixelRect(width - c, c, c, DesignHeight - 2 * c, edge)
        pixelRect(c, c, width - 2 * c, DesignHeight - 2 * c, color)
    }
}
