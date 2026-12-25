package org.opencarproject.launcher.presentation.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.NavBarBackground
import org.opencarproject.launcher.presentation.navbar.NavBarService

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
        Choice(
            title = stringResource(R.string.settings_nav_bar_background),
            options = listOf(
                NavBarBackground.LAUNCHER to stringResource(R.string.nav_bar_background_launcher),
                NavBarBackground.BLACK to stringResource(R.string.nav_bar_background_black),
            ),
            selected = settings.navBarBackground,
            onSelect = { v -> onChange { it.copy(navBarBackground = v) } },
        )
    }
}

/** One tap with root; otherwise the system's Accessibility screen. */
@Composable
private fun NavBarActivation() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalButton(
                onClick = {
                    busy = true
                    scope.launch {
                        failed = !NavBarService.enableWithRoot(context)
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
        AnimatedVisibility(failed) {
            Text(
                stringResource(R.string.settings_nav_bar_root_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
