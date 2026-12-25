package org.opencarproject.launcher.data.source

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import org.opencarproject.launcher.core.util.hasNotificationAccess
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Listens to system notifications. Enabling it also grants access to other apps'
 * MediaSessions (`MediaSessionManager.getActiveSessions` requires an enabled listener).
 *
 * The system instantiates the service, not the AppContainer; that's why state lives in the companion.
 */
class LauncherNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        Log.d(TAG, "listener connected")
        isConnected = true
        // Ones already present must not "pop" in the island on connect.
        alerted.clear()
        active.clear()
        runCatching { activeNotifications.orEmpty().forEach { active[it.key] = it } }
        alerted += active.keys
        publish()
        MediaSessionSource.onListenerConnected(this)
    }

    override fun onListenerDisconnected() {
        Log.d(TAG, "listener disconnected")
        isConnected = false
        active.clear()
        publish()
        MediaSessionSource.onListenerDisconnected()
        // The system may unbind the listener (low memory, doze, app update) and not bind it back
        // on its own: without this, no notification or media session reaches the launcher again.
        runCatching { requestRebind(ComponentName(this, LauncherNotificationListener::class.java)) }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        // The posted notification is applied to the local copy: asking the system for the whole
        // list (a binder call) on every progress update would be wasteful.
        active[sbn.key] = sbn
        publish()
        if (sbn.isGroupSummary()) {
            // Apps post the summary just before its notifications: only one still alone alerts.
            main.postDelayed({ if (active[sbn.key] === sbn && sbn.isUserFacing()) alert(sbn) }, LONE_SUMMARY_MS)
        } else if (sbn.isUserFacing()) {
            alert(sbn)
        }
    }

    private val main = Handler(Looper.getMainLooper())

    private fun alert(sbn: StatusBarNotification) {
        // Only new ones alert, or updated ones that don't request "alert only once"
        // (so a download progress or an edited chat doesn't pop on every change).
        val isNew = alerted.add(sbn.key)
        if (isNew || sbn.notification.flags and Notification.FLAG_ONLY_ALERT_ONCE == 0) {
            _posted.tryEmit(sbn)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        alerted -= sbn.key
        active -= sbn.key
        publish()
    }

    /** Active notifications by key, kept in sync with the posted/removed callbacks. */
    private val active = LinkedHashMap<String, StatusBarNotification>()

    private fun publish() {
        // "Ongoing" ones (music, navigation) already have their own module. Group summaries
        // (e.g. the "ranker_group" Android creates when bundling several from one app) repeat their
        // notifications, except when an app (some news ones) posts nothing but the summary.
        _notifications.value = active.values.filter { it.isUserFacing() }.sortedByDescending { it.postTime }
        // Google Maps / Waze don't share their route; their guidance notification is the only public data.
        val ongoing = active.values.filter { it.isOngoing }
        _navigation.value = NAVIGATION_PACKAGES.firstNotNullOfOrNull { pkg ->
            val own = ongoing.filter { it.packageName == pkg }
            own.firstOrNull { it.isGuidance() } ?: own.firstOrNull { it.notification.category != Notification.CATEGORY_PROGRESS }
        } ?: ongoing.firstOrNull { it.isGuidance() }
        _call.value = ongoing.firstOrNull { it.notification.category == Notification.CATEGORY_CALL }
    }

    /** Notifications shown to the user (neither "ongoing" nor summaries of others). */
    private fun StatusBarNotification.isUserFacing(): Boolean = !isOngoing && (!isGroupSummary() || isLoneSummary())

    /** A summary with something to say and no notification of its group behind it. */
    private fun StatusBarNotification.isLoneSummary(): Boolean {
        val extras = notification.extras
        val hasContent = listOf(Notification.EXTRA_TITLE, Notification.EXTRA_TEXT).any { !extras.getCharSequence(it).isNullOrBlank() }
        return hasContent && active.values.none { it.key != key && it.groupKey == groupKey }
    }

    companion object {
        private const val TAG = "OCP.Notif"

        /** `true` while the system keeps the listener bound. */
        @Volatile
        var isConnected = false
            private set

        /**
         * Binds the listener back if access is granted but the system dropped it. Some head-unit
         * ROMs (seen on a Unisoc K706, Android 10) kill the launcher process and never bind the
         * listener again; `requestRebind` is a no-op then (the component isn't snoozed), so the
         * component is toggled, which makes the system re-scan the package and bind it.
         */
        fun ensureBound(context: Context) {
            if (isConnected || !context.hasNotificationAccess()) return
            Log.w(TAG, "listener enabled but not bound, forcing a rebind")
            val component = ComponentName(context, LauncherNotificationListener::class.java)
            val pm = context.packageManager
            runCatching {
                pm.setComponentEnabledSetting(component, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
                pm.setComponentEnabledSetting(component, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP)
            }
        }

        /** How long a group summary waits for its notifications before it alerts by itself. */
        private const val LONE_SUMMARY_MS = 500L

        private fun StatusBarNotification.isGroupSummary(): Boolean = notification.flags and Notification.FLAG_GROUP_SUMMARY != 0

        private fun StatusBarNotification.isGuidance(): Boolean = notification.category == Notification.CATEGORY_NAVIGATION

        /** Keys that already alerted, so the island isn't repeated on every update. */
        private val alerted = mutableSetOf<String>()

        private val _posted = MutableSharedFlow<StatusBarNotification>(extraBufferCapacity = 8)

        /**
         * Event for each incoming notification worth alerting (the top island).
         * No replay: if the launcher isn't visible, they don't pile up.
         */
        val posted: SharedFlow<StatusBarNotification> = _posted.asSharedFlow()

        /** Navigation apps in order of preference (must be in the manifest's `<queries>`). */
        val NAVIGATION_PACKAGES = listOf("com.waze", "com.google.android.apps.maps")

        private val _notifications = MutableStateFlow<List<StatusBarNotification>>(emptyList())
        val notifications: StateFlow<List<StatusBarNotification>> = _notifications.asStateFlow()

        private val _navigation = MutableStateFlow<StatusBarNotification?>(null)

        /** Active guidance notification (next turn, distance, arrival) or `null` if not navigating. */
        val navigation: StateFlow<StatusBarNotification?> = _navigation.asStateFlow()

        private val _call = MutableStateFlow<StatusBarNotification?>(null)

        /** Ongoing call notification (dialing or in a call), or `null` if there is none. */
        val call: StateFlow<StatusBarNotification?> = _call.asStateFlow()
    }
}
