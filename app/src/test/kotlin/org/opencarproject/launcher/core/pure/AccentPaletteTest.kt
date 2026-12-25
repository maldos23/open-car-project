package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentPaletteTest {

    /** Hues of the accents offered in settings. */
    private val hues = listOf(175f, 140f, 270f, 330f, 28f, 5f)

    @Test
    fun hsl_convertsPrimaries() {
        assertEquals(0xFFFF0000.toInt(), AccentPalette.hsl(0f, 1f, 0.5f))
        assertEquals(0xFF00FF00.toInt(), AccentPalette.hsl(120f, 1f, 0.5f))
        assertEquals(0xFF0000FF.toInt(), AccentPalette.hsl(240f, 1f, 0.5f))
    }

    @Test
    fun tones_textOnAccentIsReadable_inBothThemes() {
        for (hue in hues) for (dark in listOf(true, false)) {
            val t = AccentPalette.tones(hue, dark)
            assertTrue("primario h=$hue dark=$dark", AccentPalette.contrast(t.primary, t.onPrimary) >= 4.5)
            assertTrue("contenedor h=$hue dark=$dark", AccentPalette.contrast(t.primaryContainer, t.onPrimaryContainer) >= 4.5)
            assertTrue("tonal h=$hue dark=$dark", AccentPalette.contrast(t.secondaryContainer, t.onSecondaryContainer) >= 4.5)
        }
    }

    @Test
    fun `icons are legible on every launcher background`() {
        for (background in listOf(0xFF000000, 0xFF0F2A1E, 0xFF808080, 0xFFF2F2F7, 0xFFFFEB3B).map { it.toInt() }) {
            assertTrue(AccentPalette.contrast(AccentPalette.legibleOn(background), background) >= 4.0)
        }
    }

    @Test
    fun `an accent that would vanish into the background is not used`() {
        val black = 0xFF000000.toInt()
        val blue = 0xFF8CD0FF.toInt()
        assertEquals(blue, AccentPalette.iconOn(black, blue))
        assertEquals(AccentPalette.legibleOn(blue), AccentPalette.iconOn(blue, blue))
    }

    @Test
    fun `dimmed icons fade to half only where they stay visible`() {
        val white = 0xFFFFFFFF.toInt()
        val black = 0xFF000000.toInt()
        assertEquals(0.5f, AccentPalette.dimAlpha(white, black), 0f)
        // Mid-gray leaves little room; no contrast at all leaves none.
        assertTrue(AccentPalette.dimAlpha(black, 0xFF808080.toInt()) >= 0.6f)
        assertEquals(1f, AccentPalette.dimAlpha(white, white), 0f)
    }
}
