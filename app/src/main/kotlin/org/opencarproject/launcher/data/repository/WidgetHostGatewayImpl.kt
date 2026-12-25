package org.opencarproject.launcher.data.repository

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import org.opencarproject.launcher.data.widget.LauncherAppWidgetHost
import org.opencarproject.launcher.core.util.openAssistant
import org.opencarproject.launcher.domain.repository.WidgetHostGateway

/**
 * Implementation of the gateway to the system. Isolates the native APIs
 * (AppWidgetHost / AppWidgetManager / PackageManager) behind [WidgetHostGateway].
 */
class WidgetHostGatewayImpl(
    private val context: Context,
    private val host: LauncherAppWidgetHost,
) : WidgetHostGateway {

    private val manager: AppWidgetManager
        get() = AppWidgetManager.getInstance(context)

    override fun allocateAppWidgetId(): Int = host.allocateAppWidgetId()

    override fun bindWidgetIfAllowed(appWidgetId: Int, provider: String): Boolean {
        val component = ComponentName.unflattenFromString(provider) ?: return false
        return manager.bindAppWidgetIdIfAllowed(appWidgetId, component)
    }

    override fun deleteWidget(appWidgetId: Int) {
        host.deleteAppWidgetId(appWidgetId)
    }

    override fun launchApp(component: String): Boolean {
        val cn = ComponentName.unflattenFromString(component) ?: return false
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(cn)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    // Fallback for when Activity.showAssist finds no default assistant (see LauncherScreen).
    override fun launchAssistant() {
        context.openAssistant()
    }
}
