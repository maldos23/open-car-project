package org.opencarproject.launcher.presentation.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.media.AudioManager
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.VolumePosition
import org.opencarproject.launcher.core.model.VolumeSize
import org.opencarproject.launcher.core.ui.theme.LauncherTheme
import org.opencarproject.launcher.data.source.StereoVolume
import org.opencarproject.launcher.presentation.common.OverlayOwner
import org.opencarproject.launcher.presentation.common.localized
import kotlin.math.roundToInt

/**
 * The launcher's volume indicator over every app: a pill near the bottom while the volume changes
 * (knob, steering wheel, dock). The stereo's own bar can't be switched off by a regular app (a
 * system window with no switch in the firmware), so this sits away from it, at the bottom.
 */
object VolumeOverlay {

    /** Hidden SDK constant; the broadcast is receivable. */
    private const val ACTION_ANDROID_VOLUME = "android.media.VOLUME_CHANGED_ACTION"

    private val settings = MutableStateFlow(LauncherSettings())
    /** Percent and a counter that grows on every change, so the same level shown twice re-arms the timer. */
    private val change = MutableStateFlow<Pair<Int, Long>?>(null)
    private var scope: CoroutineScope? = null
    private var receiver: BroadcastReceiver? = null
    private var view: ComposeView? = null
    private var owner: OverlayOwner? = null

    /** Follows the settings: called on every change from process start. */
    fun apply(context: Context, next: LauncherSettings) {
        val app = context.applicationContext
        val moved = settings.value.volumePosition != next.volumePosition || settings.value.volumeSize != next.volumeSize
        settings.value = next
        if (moved) view?.let { v ->
            val p = v.layoutParams as WindowManager.LayoutParams
            p.gravity = gravityOf(next.volumePosition)
            p.width = widthPx(app, next.volumeSize)
            runCatching { app.getSystemService(WindowManager::class.java).updateViewLayout(v, p) }
        }
        if (!next.launcherVolumeIndicator) {
            scope?.cancel(); scope = null
            receiver?.let { runCatching { app.unregisterReceiver(it) } }
            receiver = null
            hide(app)
            return
        }
        if (scope != null) return
        val stereo = StereoVolume.get() != null
        val audio = app.getSystemService(AudioManager::class.java)
        receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                val percent = if (stereo) {
                    (StereoVolume.get() ?: return) * 100f / StereoVolume.MAX
                } else {
                    audio.getStreamVolume(AudioManager.STREAM_MUSIC) * 100f / audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                }
                change.value = percent.roundToInt() to System.nanoTime()
            }
        }.also {
            // ponytail: recent Android versions no longer send VOLUME_CHANGED_ACTION to apps; QF units
            // use their firmware broadcast. Observe Settings.System volumes if other units need it.
            // Exported: both come from other processes (the firmware app, the audio service). A forged
            // one only shows the pill, since the level is always read back from the source.
            ContextCompat.registerReceiver(app, it, IntentFilter(if (stereo) StereoVolume.ACTION_CHANGED else ACTION_ANDROID_VOLUME), ContextCompat.RECEIVER_EXPORTED)
        }
        // Retry each time Home comes or goes: the permission may have been granted meanwhile.
        scope = MainScope().apply { launch { FloatingIsland.launcherVisible.collect { show(app) } } }
    }

    private fun show(app: Context) {
        if (view != null || !Settings.canDrawOverlays(app)) return
        val wm = app.getSystemService(WindowManager::class.java)
        val p = WindowManager.LayoutParams(
            widthPx(app, settings.value.volumeSize),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            // Not FLAG_NOT_TOUCHABLE: Android 12+ fades such windows to 80% (touch occlusion rules).
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = gravityOf(settings.value.volumePosition) }
        val lifecycle = OverlayOwner().also { owner = it }
        val compose = ComposeView(app.localized(settings.value.appLanguage)).apply {
            setViewTreeLifecycleOwner(lifecycle)
            setViewTreeSavedStateRegistryOwner(lifecycle)
            setContent {
                val current by settings.collectAsStateWithLifecycle()
                val last by change.collectAsStateWithLifecycle()
                LauncherTheme(themeMode = current.themeMode, accent = current.accentColor) {
                    VolumePill(last, current)
                }
            }
        }
        if (runCatching { wm.addView(compose, p) }.isFailure) return lifecycle.destroy()
        view = compose
        lifecycle.resume()
    }

    /**
     * The pill's full width: Android caps WRAP_CONTENT windows at its preferred dialog width
     * (~580 dp), which would leave the large pill no wider than the medium one.
     */
    private fun widthPx(app: Context, size: VolumeSize): Int {
        val d = SIZES.getValue(size)
        val dp = d.padH * 2 + d.icon + d.bar + d.label + d.gap * 2 + 32.dp
        val metrics = app.resources.displayMetrics
        return (dp.value * metrics.density).roundToInt().coerceAtMost(metrics.widthPixels)
    }

    private fun gravityOf(position: VolumePosition) = Gravity.CENTER_HORIZONTAL or when (position) {
        VolumePosition.TOP -> Gravity.TOP
        VolumePosition.CENTER -> Gravity.CENTER_VERTICAL
        VolumePosition.BOTTOM -> Gravity.BOTTOM
    }

    /** Debug builds only: a volume change without the hardware. */
    internal fun debugShow(percent: Int) { change.value = percent to System.nanoTime() }

    private fun hide(app: Context) {
        view?.let { runCatching { app.getSystemService(WindowManager::class.java).removeView(it) } }
        owner?.destroy()
        view = null; owner = null
    }

    @Composable
    private fun VolumePill(last: Pair<Int, Long>?, current: LauncherSettings) {
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(last) {
            if (last == null) return@LaunchedEffect
            shown = true
            delay(current.volumeShowMs.toLong())
            shown = false
        }
        val percent = last?.first ?: 0
        val fraction by animateFloatAsState(percent / 100f, label = "volume")
        val size = SIZES.getValue(current.volumeSize)
        // Slides in from the nearest edge (from the bottom when centered).
        val fromTop = current.volumePosition == VolumePosition.TOP
        AnimatedVisibility(
            visible = shown,
            enter = slideInVertically { if (fromTop) -it else it } + fadeIn(),
            exit = slideOutVertically { if (fromTop) -it else it } + fadeOut(),
        ) {
            Surface(
                Modifier.padding(
                    start = 16.dp,
                    end = 16.dp,
                    // Below the stereo's own bar at the top; above the dock at the bottom.
                    top = if (fromTop) 96.dp else 16.dp,
                    bottom = if (current.volumePosition == VolumePosition.BOTTOM) 120.dp else 16.dp,
                ),
                shape = RoundedCornerShape(size.corner),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 12.dp,
            ) {
                Row(
                    Modifier.padding(horizontal = size.padH, vertical = size.padV),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(size.gap),
                ) {
                    Icon(
                        when {
                            percent == 0 -> Icons.Rounded.VolumeOff
                            percent < 50 -> Icons.Rounded.VolumeDown
                            else -> Icons.Rounded.VolumeUp
                        },
                        contentDescription = stringResource(R.string.volume_level, percent),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(size.icon),
                    )
                    LinearProgressIndicator(
                        progress = { fraction },
                        // Shrinks on narrow screens so the percentage always fits.
                        modifier = Modifier.weight(1f, fill = false).width(size.bar).height(size.track),
                        drawStopIndicator = {},
                    )
                    Text(
                        stringResource(R.string.percent, percent),
                        style = size.text(),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.width(size.label),
                    )
                }
            }
        }
    }

    private class Dims(
        val icon: Dp, val bar: Dp, val track: Dp, val label: Dp,
        val padH: Dp, val padV: Dp, val gap: Dp, val corner: Dp,
        val text: @Composable () -> TextStyle,
    )

    /** MEDIUM is the original pill. */
    private val SIZES = mapOf(
        VolumeSize.SMALL to Dims(24.dp, 220.dp, 4.dp, 56.dp, 16.dp, 10.dp, 12.dp, 24.dp, { MaterialTheme.typography.titleMedium }),
        VolumeSize.MEDIUM to Dims(36.dp, 360.dp, 4.dp, 72.dp, 24.dp, 16.dp, 16.dp, 32.dp, { MaterialTheme.typography.titleLarge }),
        VolumeSize.LARGE to Dims(56.dp, 560.dp, 12.dp, 150.dp, 32.dp, 24.dp, 24.dp, 44.dp, { MaterialTheme.typography.headlineMedium }),
    )
}
