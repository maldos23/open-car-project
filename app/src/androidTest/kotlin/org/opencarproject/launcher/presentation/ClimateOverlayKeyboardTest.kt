package org.opencarproject.launcher.presentation

import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.WindowManager.LayoutParams
import android.view.accessibility.AccessibilityWindowInfo
import android.view.inspector.WindowInspector
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.presentation.widget.ClimateOverlay

/** The floating climate bar must never cover the on-screen keyboard of whatever app is in front. */
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29) // WindowInspector
class ClimateOverlayKeyboardTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val automation = instrumentation.uiAutomation

    @Before
    fun setUp() {
        shell("appops set ${context.packageName} SYSTEM_ALERT_WINDOW allow")
        shell("settings put secure show_ime_with_hard_keyboard 1")
        automation.serviceInfo = automation.serviceInfo.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
    }

    @After
    fun tearDown() {
        applySettings(LauncherSettings())
        shell("settings delete global policy_control")
    }

    @Test
    fun dockedBarHidesWhileTheKeyboardIsOpen() = checkBarHidesWithKeyboard()

    /** As on most head units; Android 10 then lays overlays out differently around the keyboard. */
    @Test
    fun dockedBarHidesWithoutNavigationBar() {
        shell("settings put global policy_control immersive.navigation=*")
        checkBarHidesWithKeyboard()
    }

    private fun checkBarHidesWithKeyboard() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            applySettings(LauncherSettings(climateBar = true, climateBarEverywhere = true, climateBarDocked = true))
            val before = settledBounds()
            assertTrue(
                "The bar must ask to stay behind the keyboard",
                (barView().layoutParams as LayoutParams).flags and LayoutParams.FLAG_ALT_FOCUSABLE_IM != 0,
            )

            lateinit var field: EditText
            scenario.onActivity { activity ->
                field = EditText(activity)
                activity.setContentView(field)
                field.requestFocus()
                field.post { inputMethods.showSoftInput(field, 0) }
            }
            waitFor("keyboard") { keyboard() }
            // The view, not the window list: that one also drops windows the keyboard merely covers.
            waitFor("hidden climate bar") { barView().takeIf { it.visibility != View.VISIBLE } }

            scenario.onActivity { inputMethods.hideSoftInputFromWindow(field.windowToken, 0) }
            waitFor("closed keyboard") { true.takeIf { keyboard() == null } }
            assertEquals("The bar must come back in its place", before, bounds(waitFor("climate bar again") { bar() }))
        }
    }

    /** The system's buttons sit above every overlay, so the bar must not share their place. */
    @Test
    fun dockedBarStaysClearOfTheSystemButtons() {
        ActivityScenario.launch(ComponentActivity::class.java).use {
            applySettings(LauncherSettings(climateBar = true, climateBarEverywhere = true, climateBarDocked = true))
            val bar = settledBounds()
            val buttons = waitFor("navigation bar") {
                windows().filter { it.type == AccessibilityWindowInfo.TYPE_SYSTEM }.map(::bounds).firstOrNull { it.top > bar.height() }
            }
            assertTrue("$bar is under the buttons at $buttons", !Rect.intersects(bar, buttons))
        }
    }

    /** Where the bar rests: it moves once root answered and the system's buttons were seen. */
    private fun settledBounds(): Rect {
        var last = bounds(waitFor("climate bar") { bar() })
        var since = System.currentTimeMillis()
        return waitFor("climate bar at rest") {
            val now = bar()?.let(::bounds)
            if (now != null && now != last) { last = now; since = System.currentTimeMillis() }
            last.takeIf { System.currentTimeMillis() - since > 5_000 }
        }
    }

    private val inputMethods get() = context.getSystemService(InputMethodManager::class.java)

    private fun keyboard() = windows().firstOrNull { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }

    /** Root view of the bar's own window; the keyboard probe is a plain view. */
    private fun barView(): View = WindowInspector.getGlobalWindowViews().first {
        it is ComposeView && (it.layoutParams as LayoutParams).type == LayoutParams.TYPE_APPLICATION_OVERLAY
    }

    private fun applySettings(settings: LauncherSettings) =
        instrumentation.runOnMainSync { ClimateOverlay.apply(context, settings) }

    private fun windows(): List<AccessibilityWindowInfo> = automation.windows

    /** The only window of this process that isn't an activity. */
    private fun bar() = windows().firstOrNull {
        it.type != AccessibilityWindowInfo.TYPE_APPLICATION && it.root?.packageName == context.packageName
    }

    private fun bounds(window: AccessibilityWindowInfo) = Rect().also(window::getBoundsInScreen)

    private fun <T : Any> waitFor(what: String, find: () -> T?): T {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        while (System.currentTimeMillis() < deadline) {
            find()?.let { return it }
            Thread.sleep(200)
        }
        throw AssertionError("No $what window after $TIMEOUT_MS ms: ${windows()}")
    }

    private fun shell(command: String) {
        ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
    }

    private companion object {
        const val TIMEOUT_MS = 60_000L
    }
}
