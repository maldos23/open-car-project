package org.opencarproject.launcher.presentation.navbar

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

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
    }
}
