package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioBandsTest {
    @Test fun silenceGivesFlatBars() {
        AudioBands.levels(ByteArray(1024), 4).forEach { assertEquals(0f, it, 0f) }
    }

    @Test fun bassOnlyMovesTheFirstBar() {
        val fft = ByteArray(1024)
        fft[2 * 2] = 100 // bin 2 real part: low frequency
        val l = AudioBands.levels(fft, 4)
        assertTrue(l[0] > 0.9f)
        for (i in 1..3) assertEquals(0f, l[i], 0f)
    }

    @Test fun trebleOnlyMovesTheLastBar() {
        val fft = ByteArray(1024)
        fft[2 * 500 + 1] = -100 // bin 500 imaginary part: high frequency
        val l = AudioBands.levels(fft, 4)
        assertTrue(l[3] > 0.9f)
        for (i in 0..2) assertEquals(0f, l[i], 0f)
    }

    @Test fun tinyOrEmptyCaptureIsSafe() {
        assertEquals(4, AudioBands.levels(ByteArray(0), 4).size)
        assertEquals(4, AudioBands.levels(ByteArray(8), 4).size)
    }

    @Test fun followJumpsUpAndFallsSlowly() {
        assertEquals(0.9f, AudioBands.follow(0.2f, 0.9f), 0f)
        assertEquals(0.8f, AudioBands.follow(1f, 0f), 1e-6f)
        assertEquals(0.5f, AudioBands.follow(0.55f, 0.5f), 0f)
    }
}
