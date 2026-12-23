package org.opencarproject.launcher.presentation.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.CatalogItemKind

/**
 * Apps that show a phone's Android Auto on the head unit, by preference: Open Headunit (installed
 * on purpose), then the ones head units ship with.
 */
internal val ANDROID_AUTO_RECEIVERS = listOf(
    "com.andrerinas.headunitrevived",
    "com.zjinnova.zlink",
    "com.zjinnova.zlink5",
    "com.syu.carlink",
    "com.tlink.carplay",
    "com.suding.speedplay",
    "com.autokit",
)

private const val RECEIVER_DOWNLOAD_URL = "https://github.com/andreknieriem/open-headunit/releases"

/**
 * The phone's Android Auto inside the card. The connection (USB or wireless) is the receiver app's
 * job; this card only hosts it, with the same root adb requirement as [EmbeddedMapCard].
 */
@Composable
fun AndroidAutoCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var receiver by remember { mutableStateOf(context.androidAutoReceiver()) }
    // The user may come back from installing one.
    LifecycleResumeEffect(Unit) {
        receiver = context.androidAutoReceiver()
        onPauseOrDispose { }
    }
    val packageName = receiver
    if (packageName == null) {
        EmbedMessage(R.string.android_auto_no_app, modifier, R.string.android_auto_get_app, onOpen = {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, RECEIVER_DOWNLOAD_URL.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        })
        return
    }
    key(packageName) {
        EmbeddedApp(
            CatalogItemKind.ANDROID_AUTO, packageName, R.string.android_auto_unavailable, R.string.android_auto_open,
            modifier, keepInCard = true,
        )
    }
}

private fun Context.androidAutoReceiver(): String? =
    ANDROID_AUTO_RECEIVERS.firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
