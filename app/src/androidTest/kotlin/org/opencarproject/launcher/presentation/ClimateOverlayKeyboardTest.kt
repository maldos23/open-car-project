package org.opencarproject.launcher.presentation

import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.view.accessibility.AccessibilityWindowInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.presentation.widget.ClimateOverlay

/** The floating climate bar must stay behind the on-screen keyboard of whatever app is in front. */
@RunWith(AndroidJUnit4::class)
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
    fun tearDown() = applySettings(LauncherSettings())

    @Test
    fun keyboardCoversTheDockedBar() {
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            applySettings(LauncherSettings(climateBar = true, climateBarEverywhere = true, climateBarDocked = true))
            val before = bounds(waitFor("climate bar") { bar() })

            scenario.onActivity { activity ->
                val field = EditText(activity)
                activity.setContentView(field)
                field.requestFocus()
                field.post { activity.getSystemService(InputMethodManager::class.java).showSoftInput(field, 0) }
            }
            val keyboard = waitFor("keyboard") {
                windows().firstOrNull { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }
            }
            automation.waitForIdle(1_000, TIMEOUT_MS)

            // The system stops reporting the bar once the keyboard covers it completely.
            val bar = bar() ?: return
            assertTrue(
                "Climate bar (layer ${bar.layer}) is drawn over the keyboard (layer ${keyboard.layer})",
                bar.layer < keyboard.layer,
            )
            assertEquals("The keyboard must not push the bar up", before, bounds(bar))
        }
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
