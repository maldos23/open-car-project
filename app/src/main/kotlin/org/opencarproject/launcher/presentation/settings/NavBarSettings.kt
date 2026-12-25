package org.opencarproject.launcher.presentation.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.NavBarAlign
import org.opencarproject.launcher.core.model.NavBarBackground
import org.opencarproject.launcher.core.model.NavExtraButton
import org.opencarproject.launcher.core.model.NavIconSize
import org.opencarproject.launcher.core.model.NavIconStyle
import org.opencarproject.launcher.presentation.navbar.NavAction
import org.opencarproject.launcher.presentation.navbar.NavBar
import org.opencarproject.launcher.presentation.navbar.NavBarService
import org.opencarproject.launcher.presentation.navbar.NavBarState
import org.opencarproject.launcher.presentation.navbar.NavGlyph
import org.opencarproject.launcher.presentation.navbar.RootResult
import org.opencarproject.launcher.presentation.navbar.action

/** The launcher's navigation bar: switch and, while its service is off, the way to turn it on. */
@Composable
internal fun NavBarSettings(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    val connected by NavBarService.connected.collectAsStateWithLifecycle()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SwitchRow(stringResource(R.string.settings_nav_bar), stringResource(R.string.settings_nav_bar_desc), settings.navBar) { v ->
            onChange { it.copy(navBar = v) }
        }
        AnimatedVisibility(settings.navBar && !connected) { NavBarActivation() }
        AnimatedVisibility(settings.navBar) { NavBarLook(settings, onChange) }
    }
}

/** How the bar looks. */
@Composable
private fun NavBarLook(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // The real bar, with everything chosen below; its buttons only animate.
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                // A picture for TalkBack: the working buttons are the ones at the edge of the screen.
                .clearAndSetSemantics { },
        ) { NavBar(settings, NavBarState(), onCommand = {}) }
        Text(
            stringResource(R.string.settings_nav_bar_gestures),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Catalog(
            title = stringResource(R.string.settings_nav_icon_style),
            options = listOf(
                NavIconStyle.LINE to stringResource(R.string.nav_icon_line),
                NavIconStyle.SOLID to stringResource(R.string.nav_icon_solid),
                NavIconStyle.MINIMAL to stringResource(R.string.nav_icon_minimal),
            ),
            selected = settings.navIconStyle,
            onSelect = { v -> onChange { it.copy(navIconStyle = v) } },
        ) { style, preview ->
            Row(
                preview.background(MaterialTheme.colorScheme.surfaceContainerHighest),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(NavAction.BACK, NavAction.HOME, NavAction.RECENTS).forEach { NavGlyph(it, style, MaterialTheme.colorScheme.onSurface, Modifier.size(24.dp)) }
            }
        }
        Choice(
            title = stringResource(R.string.settings_nav_bar_background),
            options = listOf(
                NavBarBackground.LAUNCHER to stringResource(R.string.nav_bar_background_launcher),
                NavBarBackground.BLACK to stringResource(R.string.nav_bar_background_black),
            ),
            selected = settings.navBarBackground,
            onSelect = { v -> onChange { it.copy(navBarBackground = v) } },
        )
        SwitchRow(stringResource(R.string.settings_nav_bar_accent), null, settings.navBarAccent) { v -> onChange { it.copy(navBarAccent = v) } }
        Choice(
            title = stringResource(R.string.settings_nav_icon_size),
            options = listOf(
                NavIconSize.SMALL to stringResource(R.string.size_small),
                NavIconSize.MEDIUM to stringResource(R.string.size_medium),
                NavIconSize.LARGE to stringResource(R.string.size_large),
            ),
            selected = settings.navIconSize,
            onSelect = { v -> onChange { it.copy(navIconSize = v) } },
        )
        Choice(
            title = stringResource(R.string.settings_nav_bar_align),
            options = listOf(
                NavBarAlign.START to stringResource(R.string.position_left),
                NavBarAlign.CENTER to stringResource(R.string.position_center),
                NavBarAlign.END to stringResource(R.string.position_right),
                NavBarAlign.SPREAD to stringResource(R.string.nav_bar_spread),
            ),
            selected = settings.navBarAlign,
            onSelect = { v -> onChange { it.copy(navBarAlign = v) } },
        )
        SwitchRow(stringResource(R.string.settings_nav_back_right), stringResource(R.string.settings_nav_back_right_desc), settings.navBackOnRight) { v ->
            onChange { it.copy(navBackOnRight = v) }
        }
        Catalog(
            title = stringResource(R.string.settings_nav_extra),
            options = listOf(
                NavExtraButton.NONE to stringResource(R.string.nav_extra_none),
                NavExtraButton.NOTIFICATIONS to stringResource(R.string.notifications),
                NavExtraButton.QUICK_SETTINGS to stringResource(R.string.nav_quick_settings),
                NavExtraButton.ASSISTANT to stringResource(R.string.element_assistant),
            ),
            selected = settings.navExtraButton,
            onSelect = { v -> onChange { it.copy(navExtraButton = v) } },
        ) { button, preview ->
            Box(preview.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                button.action?.let { NavGlyph(it, settings.navIconStyle, MaterialTheme.colorScheme.onSurface, Modifier.size(24.dp)) }
            }
        }
        SwitchRow(stringResource(R.string.settings_nav_bar_dim), stringResource(R.string.settings_nav_bar_dim_desc), settings.navBarDim) { v ->
            onChange { it.copy(navBarDim = v) }
        }
    }
}

/** One tap with root; otherwise the system's Accessibility screen. */
@Composable
private fun NavBarActivation() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf(RootResult.ON) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalButton(
                onClick = {
                    busy = true
                    scope.launch {
                        result = NavBarService.enableWithRoot(context)
                        busy = false
                    }
                },
                enabled = !busy,
                modifier = Modifier.height(48.dp),
            ) { Text(stringResource(R.string.settings_nav_bar_root)) }
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                modifier = Modifier.height(48.dp),
            ) { Text(stringResource(R.string.settings_nav_bar_permission)) }
        }
        AnimatedVisibility(result != RootResult.ON) {
            Text(
                stringResource(if (result == RootResult.NOT_STARTED) R.string.settings_nav_bar_not_started else R.string.settings_nav_bar_root_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
