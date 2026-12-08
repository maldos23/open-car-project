package org.opencarproject.launcher.presentation.widget

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.data.source.ClimateSource

/**
 * Keeps the stereo's own AC popup off once the user turned it off in the launcher: the vendor
 * app turns it back on after an ignition cycle. Asks again at process start, whenever the vendor
 * setting flips back to "shown", and each time Home comes to the front (the vendor may reset only
 * its in-memory state).
 */
object NativeAcPopupGuard {

    private var scope: CoroutineScope? = null

    /** Follows the settings: called on every change from process start. */
    fun apply(context: Context, next: LauncherSettings) {
        val app = context.applicationContext
        if (!next.hideNativeAcPopup) {
            scope?.cancel(); scope = null
            return
        }
        if (scope != null) return
        scope = MainScope().apply {
            launch {
                combine(ClimateSource.nativePopup(app), FloatingIsland.launcherVisible) { shown, home -> shown to home }
                    .collect { (shown, home) ->
                        // ponytail: the broadcast is idempotent, so re-sending on Home is cheap.
                        if (shown == true || (shown != null && home)) ClimateSource.setNativePopup(app, false)
                    }
            }
        }
    }
}
