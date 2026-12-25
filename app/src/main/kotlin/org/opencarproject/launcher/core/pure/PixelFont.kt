package org.opencarproject.launcher.core.pure

/** Tiny bitmap fonts of the pixel speedometers; they only carry the characters a speedometer needs. */
class PixelFont private constructor(val glyphWidth: Int, val glyphHeight: Int, private val glyphs: Map<Char, PixelSprite>) {

    /** Whether every character of [text] can be drawn. */
    fun supports(text: String): Boolean = text.all { it in glyphs }

    /** Width of [text] in pixels, with one empty column between characters. */
    fun width(text: String): Int = if (text.isEmpty()) 0 else text.length * (glyphWidth + 1) - 1

    /** Calls [pixel] with the position of each lit pixel of [text]; unknown characters are left blank. */
    inline fun forEachPixel(text: String, pixel: (x: Int, y: Int) -> Unit) {
        text.forEachIndexed { index, char ->
            for (y in 0 until glyphHeight) for (x in 0 until glyphWidth) {
                if (isLit(char, x, y)) pixel(index * (glyphWidth + 1) + x, y)
            }
        }
    }

    fun isLit(char: Char, x: Int, y: Int): Boolean = glyphs[char]?.at(x, y) != null

    companion object {
        private fun font(width: Int, height: Int, vararg glyphs: Pair<Char, String>): PixelFont =
            PixelFont(
                width,
                height,
                glyphs.associate { (char, rows) ->
                    val sprite = PixelSprite.parse(rows.split(' '), "#")
                    require(sprite.width == width && sprite.height == height) { "Glyph '$char' is not ${width}x$height" }
                    char to sprite
                },
            )

        /** 5x7 font of the speed itself (digits and "GPS"). */
        val LARGE = font(
            5, 7,
            '0' to ".###. ##.## ##.## ##.## ##.## ##.## .###.",
            '1' to "..##. .###. ..##. ..##. ..##. ..##. .####",
            '2' to "####. ...## ...## .###. ##... ##... #####",
            '3' to "####. ...## ...## .###. ...## ...## ####.",
            '4' to "##.## ##.## ##.## ##### ...## ...## ...##",
            '5' to "##### ##... ##... ####. ...## ...## ####.",
            '6' to ".###. ##... ##... ####. ##.## ##.## .###.",
            '7' to "##### ...## ...## ..##. ..##. .##.. .##..",
            '8' to ".###. ##.## ##.## .###. ##.## ##.## .###.",
            '9' to ".###. ##.## ##.## .#### ...## ...## .###.",
            'G' to ".#### ##... ##... ##.## ##.## ##.## .####",
            'P' to "####. ##.## ##.## ####. ##... ##... ##...",
            'S' to ".#### ##... ##... .###. ...## ...## ####.",
        )

        /** 3x5 font of the unit ("KM/H" and "MPH"). */
        val SMALL = font(
            3, 5,
            'K' to "#.# #.# ##. #.# #.#",
            'M' to "#.# ### ### #.# #.#",
            'H' to "#.# #.# ### #.# #.#",
            'P' to "### #.# ### #.. #..",
            '/' to "..# ..# .#. #.. #..",
        )

        /** Heart of the "lives" speedometer. */
        val HEART: PixelSprite = PixelSprite.parse(
            listOf(".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."),
            "#",
        )
    }
}
