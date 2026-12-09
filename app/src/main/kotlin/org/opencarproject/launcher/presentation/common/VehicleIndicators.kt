package org.opencarproject.launcher.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.opencarproject.launcher.R
import org.opencarproject.launcher.data.source.VehicleSignals

/** Dashboard-style tell-tales in the dock: headlights on, reverse gear. Nothing while both are off. */
@Composable
fun VehicleIndicators(modifier: Modifier = Modifier) {
    val state by remember { VehicleSignals.observe() }.collectAsStateWithLifecycle(VehicleSignals.State())
    if (!state.headlights && !state.reverse) return
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (state.headlights) {
            Icon(
                painter = painterResource(R.drawable.ic_headlight),
                contentDescription = stringResource(R.string.vehicle_headlights_on),
                // Dashboard convention: the low-beam tell-tale is green, on light and dark themes.
                tint = TELLTALE_GREEN,
                modifier = Modifier.size(32.dp),
            )
        }
        if (state.headlights && state.reverse) Spacer(Modifier.width(12.dp))
        if (state.reverse) {
            val description = stringResource(R.string.vehicle_reverse_gear)
            Box(
                Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                    .semantics { contentDescription = description },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.vehicle_gear_reverse),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private val TELLTALE_GREEN = Color(0xFF2EB84B)
