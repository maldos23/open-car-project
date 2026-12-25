package org.opencarproject.launcher.presentation.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.opencarproject.launcher.R

/** Says what was just removed and offers to undo it, with a target easy to hit in a moving car. */
@Composable
fun UndoBar(text: String, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 6.dp,
    ) {
        Row(Modifier.padding(start = 24.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f, fill = false))
            TextButton(
                onClick = onUndo,
                modifier = Modifier.padding(start = 12.dp).heightIn(min = 56.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.inversePrimary),
            ) {
                Text(stringResource(R.string.undo), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** How long an undo stays: [baseMs], or longer if the user asked for more time in Accessibility. */
@Composable
fun undoTimeoutMs(baseMs: Long): Long {
    val recommended = LocalAccessibilityManager.current
        ?.calculateRecommendedTimeoutMillis(baseMs, containsText = true, containsControls = true) ?: baseMs
    // With TalkBack it may be "forever" (Long.MAX_VALUE), and what was removed has to go at some point.
    return recommended.coerceAtMost(MAX_UNDO_MS)
}

private const val MAX_UNDO_MS = 120_000L
