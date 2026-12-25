package org.opencarproject.launcher.core.pure

/**
 * Tells turns apart in a navigation app's guidance notification, which is reposted every few
 * meters with a new distance.
 */
object RouteStep {

    // A figure and its short unit: "200 m", "1,5 km", "0.3 mi", "10:45".
    private val figures = Regex("""\d[\d.,:]*\s*(?:\p{L}{1,3}\b)?""")

    /** The same for every update of one turn: what the notification says, without its figures. */
    fun id(title: String, text: String): String =
        "$title $text".replace(figures, " ").split(Regex("""\s+""")).filter { it.isNotEmpty() }.joinToString(" ")
}
