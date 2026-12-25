package org.opencarproject.launcher.presentation.navbar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.BackgroundStyle
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.NavBarBackground
import org.opencarproject.launcher.core.pure.AccentPalette
import org.opencarproject.launcher.core.pure.NavBarMath

/** What a button of the navigation bar does. */
enum class NavAction(val label: Int) {
    BACK(R.string.nav_back),
    HOME(R.string.nav_home),
    RECENTS(R.string.nav_recents),
}

/** Same color as the launcher's flat background, or the theme's surface behind the other styles. */
@Composable
private fun barColor(settings: LauncherSettings): Color = when (settings.navBarBackground) {
    NavBarBackground.BLACK -> Color.Black
    NavBarBackground.LAUNCHER ->
        settings.backgroundColor?.takeIf { settings.background == BackgroundStyle.SOLID }?.let(::Color)
            ?: MaterialTheme.colorScheme.surface
}

/** The launcher's navigation bar: three plain line icons on the launcher's background color. */
@Composable
fun NavBar(settings: LauncherSettings, onAction: (NavAction) -> Unit, modifier: Modifier = Modifier) {
    val background = barColor(settings)
    val ink = Color(
        if (settings.navBarAccent) AccentPalette.iconOn(background.toArgb(), MaterialTheme.colorScheme.primary.toArgb())
        else AccentPalette.legibleOn(background.toArgb()),
    )
    BoxWithConstraints(modifier.fillMaxSize().background(background)) {
        val buttons = NavAction.entries.let { if (settings.navBackOnRight) it.reversed() else it }
        val slot = NavBarMath.slot(buttons.size, maxWidth.value, settings.navIconSize.slotDp.toFloat())
        buttons.forEachIndexed { index, action ->
            val x = NavBarMath.offset(index, buttons.size, maxWidth.value, slot, settings.navBarAlign)
            NavButton(action, settings, ink, Modifier.offset(x = x.dp).width(slot.dp)) { onAction(action) }
        }
    }
}

/** As tall as the bar and wide enough to hit without looking. */
@Composable
private fun NavButton(action: NavAction, settings: LauncherSettings, ink: Color, modifier: Modifier, onClick: () -> Unit) {
    val label = stringResource(action.label)
    Box(
        modifier
            .fillMaxHeight()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        NavGlyph(action, settings.navIconStyle, ink, Modifier.size(settings.navIconSize.iconDp.dp))
    }
}
