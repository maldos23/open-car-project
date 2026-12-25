package org.opencarproject.launcher.presentation.navbar

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import org.opencarproject.launcher.core.pure.ServiceList
import org.opencarproject.launcher.data.source.RootShell

/**
 * Replaces the look of the system's back / home / recents buttons. Only an accessibility service
 * may draw above the system bars and press those buttons; this one asks for no events and can't
 * read the screen (see `res/xml/nav_bar_service.xml`). The system's bar stays underneath, so if the
 * launcher stops, the car is never left without buttons.
 */
class NavBarService : AccessibilityService() {

    private var window: NavBarWindow? = null

    override fun onServiceConnected() {
        window?.stop()
        window = NavBarWindow(this).also { it.start() }
        _connected.value = true
    }

    override fun onUnbind(intent: Intent?): Boolean {
        stop()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        stop()
        super.onDestroy()
    }

    private fun stop() {
        window?.stop() ?: return
        window = null
        _connected.value = false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    companion object {
        private val _connected = MutableStateFlow(false)
        /** The user has switched the service on. */
        val connected: StateFlow<Boolean> = _connected

        /** Switches the service on with root, keeping the other ones, and waits until it runs. */
        suspend fun enableWithRoot(context: Context): RootResult {
            val app = context.applicationContext
            val current = Settings.Secure.getString(app.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            val component = ComponentName(app, NavBarService::class.java).flattenToString()
            // Taken off first: writing the same list again would not restart a service that crashed.
            val command = "settings put secure enabled_accessibility_services '${ServiceList.remove(current, component)}' && " +
                "settings put secure enabled_accessibility_services '${ServiceList.add(current, component)}' && " +
                "settings put secure accessibility_enabled 1"
            // On its own: blocking I/O can't be cancelled, and an unanswered prompt must not hold the screen.
            val root = CoroutineScope(Dispatchers.IO).async { RootShell.run(app, command) }
            if (withTimeoutOrNull(ROOT_WAIT_MS) { root.await() } != true) return RootResult.NO_ROOT
            return if (withTimeoutOrNull(START_WAIT_MS) { connected.first { it } } == true) RootResult.ON else RootResult.NOT_STARTED
        }

        private const val ROOT_WAIT_MS = 60_000L
        private const val START_WAIT_MS = 8_000L
    }
}

/** What came of switching the service on with root. */
enum class RootResult { ON, NO_ROOT, NOT_STARTED }
