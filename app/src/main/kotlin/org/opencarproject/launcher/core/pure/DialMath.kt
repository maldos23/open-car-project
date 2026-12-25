package org.opencarproject.launcher.core.pure

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/** Android-independent math of the speedometer gauges. */
object DialMath {

    private const val SCALE_STEP = 20

    /** End of the gauge scale: a round number that leaves about a quarter of it for the red zone from [redline] on. */
    fun scaleEnd(redline: Float): Int {
        val steps = ceil(redline.coerceAtLeast(1f) * 4 / 3 / SCALE_STEP - 0.001f).toInt()
        return steps.coerceAtLeast(2) * SCALE_STEP
    }

    /** Position of [value] on a scale from 0 to [end], pinned to 0..1. */
    fun fraction(value: Float, end: Int): Float = if (end <= 0) 0f else (value / end).coerceIn(0f, 1f)

    /** How many of [count] segments are lit; any movement lights at least the first one. */
    fun litSegments(fraction: Float, count: Int): Int {
        val lit = (fraction.coerceIn(0f, 1f) * count).roundToInt()
        return if (lit == 0 && fraction > 0.01f) 1 else lit
    }

    /**
     * Position of an odometer drum: the integer part is the digit and the fraction how far the next
     * one has rolled in. [place] is 1, 10, 100... Drums rest on whole digits and only roll around
     * the half, so a steady speed always reads as its rounded value.
     */
    fun drum(value: Float, place: Int): Float {
        val v = value.coerceAtLeast(0f)
        val base = floor(v)
        val roll = ((v - base - ROLL_START) / (1f - 2 * ROLL_START)).coerceIn(0f, 1f)
        val whole = base.toInt()
        val digit = (whole / place) % 10
        // A higher drum only rolls along with the one below when that one goes from 9 to 0.
        return if ((whole + 1) % place == 0) digit + roll else digit.toFloat()
    }

    private const val ROLL_START = 0.42f
}

/** Lit segments (`a`..`g`, clockwise from the top, `g` in the middle) of a seven-segment display. */
object SevenSegment {
    const val ALL = "abcdefg"

    fun segments(char: Char): String = when (char) {
        '0' -> "abcdef"
        '1' -> "bc"
        '2' -> "abged"
        '3' -> "abgcd"
        '4' -> "fgbc"
        '5', 'S' -> "afgcd"
        '6' -> "afgedc"
        '7' -> "abc"
        '8' -> ALL
        '9' -> "abcdfg"
        'G' -> "afedc"
        'P' -> "abfge"
        else -> ""
    }
}
