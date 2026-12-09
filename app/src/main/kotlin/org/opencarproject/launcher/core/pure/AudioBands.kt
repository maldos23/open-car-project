package org.opencarproject.launcher.core.pure

import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow

/** Turns the audio output's spectrum into one level per bar, so the bars follow the music. */
object AudioBands {

    /**
     * Levels in 0..1 for [count] bars from an 8-bit FFT as `android.media.audiofx.Visualizer`
     * gives it (`[re0, reN/2, re1, im1, re2, im2, …]`). Bands are log-spaced from bass to treble
     * (like the ear hears them); each takes its loudest bin on a log scale so quiet treble still moves.
     */
    fun levels(fft: ByteArray, count: Int): FloatArray {
        val bins = fft.size / 2
        val out = FloatArray(count)
        if (bins < 2 || count < 1) return out
        fun edge(i: Int) = if (i >= count) bins else max(1, (bins - 1.0).pow(i.toDouble() / count).toInt())
        for (b in 0 until count) {
            val lo = edge(b)
            val hi = max(lo + 1, edge(b + 1))
            var peak = 0f
            for (k in lo until minOf(hi, bins)) peak = max(peak, hypot(fft[2 * k].toFloat(), fft[2 * k + 1].toFloat()))
            out[b] = (ln(1f + peak) / ln(1f + FULL_SCALE)).coerceIn(0f, 1f)
        }
        return out
    }

    /** Jumps up on a beat, falls back gently: what a level meter does between captures. */
    fun follow(previous: Float, target: Float): Float =
        if (target >= previous) target else max(target, previous * DECAY)

    // ponytail: fixed full scale with the Visualizer's normalized mode; per-band auto-gain if it looks flat on some head units.
    private const val FULL_SCALE = 64f
    private const val DECAY = 0.8f
}
