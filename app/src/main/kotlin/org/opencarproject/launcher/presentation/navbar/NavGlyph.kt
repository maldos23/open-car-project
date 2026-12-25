package org.opencarproject.launcher.presentation.navbar

import androidx.compose.foundation.Canvas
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

/** Navigation icons drawn on a 24-unit grid, all with the same rounded stroke. */
@Composable
internal fun NavGlyph(action: NavAction, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        when (action) {
            NavAction.BACK -> back(color)
            NavAction.HOME -> home(color)
            NavAction.RECENTS -> recents(color)
        }
    }
}

/** Pixels per grid unit. */
private val DrawScope.u get() = size.minDimension / 24f

private val DrawScope.line get() = Stroke(width = 2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.back(color: Color) {
    val chevron = Path().apply {
        moveTo(14.5f * u, 5.5f * u)
        lineTo(8f * u, 12f * u)
        lineTo(14.5f * u, 18.5f * u)
    }
    drawPath(chevron, color, style = line)
}

private fun DrawScope.home(color: Color) = drawCircle(color, radius = 7f * u, style = line)

private fun DrawScope.recents(color: Color) =
    drawRoundRect(color, Offset(5.5f * u, 5.5f * u), Size(13f * u, 13f * u), CornerRadius(3.5f * u), style = line)
