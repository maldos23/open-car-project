package org.opencarproject.launcher.presentation.widget

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Point
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.opencarproject.launcher.data.embed.RootAdb
import org.opencarproject.launcher.data.source.RootShell
import java.util.concurrent.Executors
import kotlin.math.roundToInt
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.ThemeMode
import org.opencarproject.launcher.core.pure.DockedStrip
import org.opencarproject.launcher.core.pure.KeyboardSpace
import org.opencarproject.launcher.presentation.common.OverlayOwner
import org.opencarproject.launcher.presentation.common.localized
import org.opencarproject.launcher.core.ui.theme.LauncherTheme

/**
 * The climate bar floating over every app, Home included, with the same slide-up animation.
 * The window wraps the bar (zero-sized while it is hidden) and takes no focus, so the app below
 * keeps the keyboard and every touch outside the bar. Needs "display over other apps"; until then Home shows its own bar.
 *
 * Docked, the bar is a full-width strip that is always shown, and `wm overscan` (through [RootAdb])
 * shrinks the area every app lays out in so nothing ends up under it. Android 10 and older only.
 * Where the system's buttons are on screen the strip goes below them, at the very bottom.
 * Elsewhere it hides while the on-screen keyboard is open, which would otherwise cut it in half.
 */
object ClimateOverlay {

    /** Height of the docked strip, reserved at the bottom of the display. */
    private const val DOCKED_HEIGHT_DP = 52
    /** Taller than any navigation bar. */
    private const val MAX_BAR_DP = 96

    /** Root shell calls in order, off the main thread. */
    private val shell = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var reserved = false
    private val _reservedPx = MutableStateFlow(0)
    /** Pixels asked to be kept free at the bottom of the display for the docked strip. */
    val reservedPx: StateFlow<Int> = _reservedPx
    private val _doubledPx = MutableStateFlow(0)
    /**
     * Android 10 insets edge-to-edge apps by the reserved area twice. The part Home must not leave
     * empty above the buttons; 0 without them, where the strip uses both halves.
     */
    val doubledPx: StateFlow<Int> = _doubledPx
    /** Seen once, kept: a full-screen app that hides the buttons must not make every app resize. */
    private var buttons = false
    /** Whether the display area was reserved; `null` until root answers. */
    private var applied: Boolean? = null
    private val below get() = buttons && applied == true
    private var docked = false

    private val _active = MutableStateFlow(false)
    /** The overlay is up, so Home must not draw a second bar. */
    val active: StateFlow<Boolean> = _active

    private val settings = MutableStateFlow(LauncherSettings())
    private var scope: CoroutineScope? = null
    private var view: ComposeView? = null
    private var owner: OverlayOwner? = null
    private var keyboardProbe: View? = null

    /** Follows the settings: called on every change from process start. */
    fun apply(context: Context, next: LauncherSettings) {
        val app = context.applicationContext
        settings.value = next
        if (!(next.climateBar && next.climateBarEverywhere)) {
            scope?.cancel(); scope = null
            hide(app)
            return
        }
        if (scope != null && docked == next.climateBarDocked) return
        scope?.cancel(); hide(app)
        docked = next.climateBarDocked
        // Retry each time Home comes or goes: the permission may have been granted meanwhile.
        scope = MainScope().apply { launch { FloatingIsland.launcherVisible.collect { show(app) } } }
    }

    fun canDraw(context: Context) = Settings.canDrawOverlays(context)

    private fun show(app: Context) {
        if (view != null || !canDraw(app)) return
        val wm = app.getSystemService(WindowManager::class.java)
        val heightPx = (DOCKED_HEIGHT_DP * app.resources.displayMetrics.density).roundToInt()
        val p = WindowManager.LayoutParams(
            if (docked) WindowManager.LayoutParams.MATCH_PARENT else WindowManager.LayoutParams.WRAP_CONTENT,
            if (docked) heightPx else WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            // Not FLAG_NOT_TOUCHABLE: Android 12+ fades such windows to 80% (touch occlusion rules).
            // Docked: no limits, so [place] can push it into the overscan strip.
            // ALT_FOCUSABLE_IM with NOT_FOCUSABLE: still no focus, but the window stays behind the keyboard,
            // which Android otherwise puts right above the app being typed in, so under every overlay.
            // LAYOUT_IN_SCREEN: the keyboard shrinks the area below it, and would push the bar up.
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                if (docked) WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS else 0,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            if (docked) place(this, heightPx, displayPx = 0)
        }
        val lifecycle = OverlayOwner().also { owner = it }
        val compose = ComposeView(app.localized(settings.value.appLanguage)).apply {
            setViewTreeLifecycleOwner(lifecycle)
            setViewTreeSavedStateRegistryOwner(lifecycle)
            setContent {
                val current by settings.collectAsStateWithLifecycle()
                // The docked strip is always black, so it always uses the dark palette for its text.
                LauncherTheme(themeMode = if (docked) ThemeMode.DARK else current.themeMode, accent = current.accentColor) {
                    if (docked) {
                        ClimateBar(docked = true)
                    } else {
                        // Same place as on Home; the padding keeps the slide inside the window.
                        Box(Modifier.padding(bottom = 104.dp)) { ClimateBar() }
                    }
                }
            }
        }
        if (runCatching { wm.addView(compose, p) }.isFailure) return lifecycle.destroy()
        view = compose
        if (docked) {
            var displayPx = 0
            fun update() {
                if (view !== compose) return
                place(p, heightPx, displayPx)
                runCatching { wm.updateViewLayout(compose, p) }
            }
            reserve(app, heightPx, ::update)
            val maxBarPx = (MAX_BAR_DP * app.resources.displayMetrics.density).roundToInt()
            keyboardProbe = addKeyboardProbe(app, wm) { open, display, gap ->
                // Below the buttons it is also below the keyboard, and hiding it would leave a gap.
                compose.visibility = if (open && !below) View.INVISIBLE else View.VISIBLE
                if (!open && !buttons && DockedStrip.hasButtons(gap, heightPx, maxBarPx)) {
                    buttons = true
                    reserve(app, heightPx, ::update)
                }
                // Rotating the display moves its end.
                if (display != displayPx) { displayPx = display; update() }
            }
        }
        lifecycle.resume()
        _active.value = true
    }

    private fun reserve(app: Context, heightPx: Int, onDone: () -> Unit) {
        val px = DockedStrip.reserve(heightPx, buttons)
        val whole = buttons
        applied = null
        reserved = true
        _reservedPx.value = px
        overscan(app, "0,0,0,$px") { done ->
            // An answer that arrives after a newer request, or once hidden, no longer counts.
            if (!reserved || _reservedPx.value != px) return@overscan
            applied = done
            _doubledPx.value = if (done && whole) px else 0
            onDone()
        }
    }

    /** Overlays are laid out above the overscan strip and the buttons (FLAG_LAYOUT_IN_OVERSCAN is ignored for them). */
    private fun place(p: WindowManager.LayoutParams, heightPx: Int, displayPx: Int) {
        // From the top the place is exact, whether or not the buttons are showing.
        val fromTop = below && displayPx > 0
        p.gravity = (if (fromTop) Gravity.TOP else Gravity.BOTTOM) or Gravity.CENTER_HORIZONTAL
        p.y = when {
            fromTop -> displayPx - heightPx
            // Nothing was reserved: over the app, but whole.
            buttons || applied == false -> 0
            else -> -DockedStrip.reserve(heightPx, false)
        }
    }

    /**
     * Overlays get no keyboard callbacks, but the visible part of one laid out as normal content ends
     * at the keyboard: an invisible full-height 1 px column tells when it opens and closes.
     * A keyboard in full-screen (extract) mode takes no space, so it is not detected.
     */
    private fun addKeyboardProbe(app: Context, wm: WindowManager, onChange: (open: Boolean, displayPx: Int, gapPx: Int) -> Unit): View? {
        val p = WindowManager.LayoutParams(
            1,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            alpha = 0f
        }
        val probe = View(app)
        probe.viewTreeObserver.addOnGlobalLayoutListener {
            @Suppress("DEPRECATION")
            val displayPx = Point().also { probe.display?.getRealSize(it) }.y
            // Not the view's height: depending on the system bars Android shrinks the window or only its visible part.
            val visible = Rect().also(probe::getWindowVisibleDisplayFrame)
            val open = KeyboardSpace.isKeyboardOpen(displayPx, visible.height())
            // Posted: the change belongs to another window, not to this layout pass.
            probe.post { if (keyboardProbe === probe) onChange(open, displayPx, displayPx - visible.bottom) }
        }
        return probe.takeIf { runCatching { wm.addView(it, p) }.isSuccess }
    }

    private fun hide(app: Context) {
        val wm = app.getSystemService(WindowManager::class.java)
        listOfNotNull(view, keyboardProbe).forEach { runCatching { wm.removeView(it) } }
        keyboardProbe = null
        owner?.destroy()
        view = null; owner = null
        if (reserved) {
            reserved = false; applied = null
            _reservedPx.value = 0; _doubledPx.value = 0
            overscan(app, "reset")
        }
        _active.value = false
    }

    /** Removed in Android 11. Without root the bar still shows, it just covers the app. */
    private fun overscan(app: Context, area: String, onDone: (Boolean) -> Unit = {}) = shell.execute {
        val command = "wm overscan $area"
        val done = Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q && (
            runCatching { RootAdb.connect(app, this).shell(command).exitCode == 0 }.onFailure { RootAdb.reset(this) }.getOrDefault(false) ||
                RootShell.run(app, command)
            )
        main.post { onDone(done) }
    }
}
