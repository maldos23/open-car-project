package org.opencarproject.launcher.presentation.navbar

import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import org.opencarproject.launcher.core.model.NavIconStyle

/**
 * Navigation icons drawn on a 24-unit grid, all with the same rounded stroke. [tap] goes 0..1..0
 * after a tap and [lit] is 1 while home is in front; both are read while drawing, so the animations
 * never recompose the bar.
 */
@Composable
internal fun NavGlyph(action: NavAction, style: NavIconStyle, color: Color, modifier: Modifier = Modifier, tap: () -> Float = { 0f }, lit: () -> Float = { 0f }) {
    val icon = when (action) {
        NavAction.NOTIFICATIONS -> if (style == NavIconStyle.SOLID) Icons.Rounded.Notifications else Icons.Outlined.Notifications
        NavAction.QUICK_SETTINGS -> Icons.Rounded.Tune
        NavAction.ASSISTANT -> if (style == NavIconStyle.SOLID) Icons.Rounded.Mic else Icons.Outlined.Mic
        else -> null
    }
    if (icon != null) return Icon(icon, contentDescription = null, tint = color, modifier = modifier)
    Canvas(modifier) {
        when (action) {
            // Leans towards where it goes.
            NavAction.BACK -> translate(left = -4f * u * tap()) { back(style, color) }
            NavAction.HOME -> home(style, color, tap(), lit())
            NavAction.RECENTS -> recents(style, color, tap())
            else -> Unit // Drawn as an icon above.
        }
    }
}

/** Pixels per grid unit. */
private val DrawScope.u get() = size.minDimension / 24f

private fun DrawScope.line(units: Float = 2f) = Stroke(width = units * u, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.back(style: NavIconStyle, color: Color) {
    val solid = style == NavIconStyle.SOLID
    val arrow = Path().apply {
        moveTo(14.5f * u, 5.5f * u)
        lineTo(8f * u, 12f * u)
        lineTo(14.5f * u, 18.5f * u)
        if (solid) close()
    }
    if (solid) drawPath(arrow, color)
    // The outline also rounds the corners of the filled arrow.
    drawPath(arrow, color, style = line(if (solid) 3f else 2f))
}

/** Lights up from the middle on a tap, and stays lit at home; the solid and minimal ones swell on a tap. */
private fun DrawScope.home(style: NavIconStyle, color: Color, tap: Float, lit: Float) = when (style) {
    NavIconStyle.LINE -> {
        drawCircle(color, radius = 7f * u, style = line())
        drawCircle(color, radius = (3.5f * lit + (4.5f - 3f * lit) * tap).coerceAtLeast(0f) * u)
    }
    NavIconStyle.SOLID -> {
        drawCircle(color, radius = (8f - 2.5f * lit + 2f * tap) * u)
        drawCircle(color, radius = 9f * u, style = line(1.5f), alpha = lit)
    }
    NavIconStyle.MINIMAL -> {
        val half = (8f + 2f * lit + 2f * tap) * u
        drawRoundRect(color, Offset(center.x - half, 10f * u), Size(half * 2, 4f * u), CornerRadius(2f * u))
    }
}

/** Fans out like a stack of cards on a tap. */
private fun DrawScope.recents(style: NavIconStyle, color: Color, tap: Float) {
    val spread = 3f * tap
    when (style) {
        NavIconStyle.LINE -> {
            fun card(shift: Float, alpha: Float) =
                drawRoundRect(color, Offset((5.5f + shift) * u, 5.5f * u), Size(13f * u, 13f * u), CornerRadius(3.5f * u), style = line(), alpha = alpha)
            if (tap > 0f) card(spread, alpha = 0.45f)
            card(-spread, alpha = 1f)
        }
        NavIconStyle.SOLID -> {
            fun card(shift: Float, alpha: Float) =
                drawRoundRect(color, Offset((4.5f + shift) * u, 4.5f * u), Size(15f * u, 15f * u), CornerRadius(4f * u), alpha = alpha)
            if (tap > 0f) card(spread, alpha = 0.45f)
            card(-spread, alpha = 1f)
        }
        NavIconStyle.MINIMAL -> for (x in listOf(7f - spread, 12f, 17f + spread)) {
            drawLine(color, Offset(x * u, 7f * u), Offset(x * u, 17f * u), strokeWidth = 2f * u, cap = StrokeCap.Round)
        }
    }
}
