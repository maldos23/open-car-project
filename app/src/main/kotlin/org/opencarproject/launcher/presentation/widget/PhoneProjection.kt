package org.opencarproject.launcher.presentation.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import org.opencarproject.launcher.R
import org.opencarproject.launcher.data.embed.EmbedSlot
import org.opencarproject.launcher.data.source.PhoneLinkSource
import org.opencarproject.launcher.presentation.grid.LocalModuleShape

/**
 * The connected phone's Android Auto or CarPlay, in place of the grid between the top bar and the
 * dock. ZLink owns the connection, video and audio; this only hosts its window.
 */
@Composable
fun PhoneProjection(modifier: Modifier = Modifier) {
    EmbeddedApp(
        EmbedSlot.PHONE, PhoneLinkSource.ZLINK, R.string.phone_projection_unavailable, R.string.phone_projection_open,
        modifier.clip(LocalModuleShape.current), keepInCard = true,
    )
}
