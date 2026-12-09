package org.opencarproject.launcher.presentation.common

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.audiofx.Visualizer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.pure.AudioBands

/**
 * Live levels of what is playing, from the audio output mix (`Visualizer` on session 0, which
 * needs the microphone permission). One capture is shared by every bar meter on screen and runs
 * only while at least one is shown.
 */
object MusicLevels {
    const val BANDS = 4

    private val wanted = MutableStateFlow(false)
    private val levels = MutableStateFlow<FloatArray?>(null)
    private var visualizer: Visualizer? = null
    private var users = 0

    /** Follows the settings: called on every change from process start. */
    fun apply(next: LauncherSettings) {
        wanted.value = next.musicReactiveBars
    }

    fun canListen(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    // Main thread only (composition effects), so the counter needs no lock.
    internal fun acquire() {
        if (users++ == 0) visualizer = open()
    }

    internal fun release() {
        if (--users > 0) return
        visualizer?.release()
        visualizer = null
        levels.value = null
    }

    /** `null` when the device refuses the capture: the bars keep their own animation. */
    private fun open(): Visualizer? = runCatching {
        Visualizer(0).apply {
            captureSize = Visualizer.getCaptureSizeRange()[1].coerceAtMost(1024)
            setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(v: Visualizer?, wave: ByteArray?, rate: Int) = Unit
                    override fun onFftDataCapture(v: Visualizer?, fft: ByteArray?, rate: Int) {
                        fft ?: return
                        val prev = levels.value
                        val next = AudioBands.levels(fft, BANDS)
                        levels.value = FloatArray(BANDS) { AudioBands.follow(prev?.get(it) ?: 0f, next[it]) }
                    }
                },
                Visualizer.getMaxCaptureRate(),
                false,
                true,
            )
            enabled = true
        }
    }.getOrNull()

    /**
     * One animated level (0..1) per bar while [active] (playing), the setting is on and the
     * capture works; `null` otherwise, so the caller draws its usual animation. Read the values
     * in the draw phase: they change every frame without recomposing.
     */
    @Composable
    fun rememberLevels(active: Boolean): List<Animatable<Float, AnimationVector1D>>? {
        val context = LocalContext.current
        val on by wanted.collectAsState()
        if (!active || !on || !canListen(context)) return null
        DisposableEffect(Unit) {
            acquire()
            onDispose { release() }
        }
        val live by levels.collectAsState()
        if (live == null) return null
        val bars = remember { List(BANDS) { Animatable(0f) } }
        // Captures come ~20 times a second; glide between them so the bars move smoothly.
        LaunchedEffect(bars) {
            levels.collectLatest { l ->
                l ?: return@collectLatest
                coroutineScope { bars.forEachIndexed { i, a -> launch { a.animateTo(l[i], tween(60, easing = LinearEasing)) } } }
            }
        }
        return bars
    }
}
