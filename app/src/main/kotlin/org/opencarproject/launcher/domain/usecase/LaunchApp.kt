package org.opencarproject.launcher.domain.usecase

import org.opencarproject.launcher.domain.repository.WidgetHostGateway

/** Launches an app by its "package/activity" component; `false` if it can't be opened (e.g. uninstalled). */
class LaunchApp(private val host: WidgetHostGateway) {
    operator fun invoke(component: String): Boolean = host.launchApp(component)
}
