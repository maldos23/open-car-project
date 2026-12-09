package org.opencarproject.launcher.data.source

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.opencarproject.launcher.core.pure.ForegroundApp

/** The app in front, read from usage events; needs "usage access" (else always `null`). */
object ForegroundSource {

    private const val POLL_MS = 1_000L
    /** How far back the first read looks for the app already in front. */
    private const val LOOKBACK_MS = 60 * 60_000L

    fun canRead(context: Context): Boolean {
        val ops = context.getSystemService(AppOpsManager::class.java)
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    // ponytail: polls once a second only while collected; a listener API for this doesn't exist.
    fun packages(context: Context): Flow<String?> = flow {
        val usage = context.getSystemService(UsageStatsManager::class.java)
        var current: String? = null
        var since = System.currentTimeMillis() - LOOKBACK_MS
        while (true) {
            if (canRead(context)) {
                val now = System.currentTimeMillis()
                current = ForegroundApp.latest(read(usage, since, now), current)
                since = now
            } else {
                current = null
            }
            emit(current)
            delay(POLL_MS)
        }
    }.distinctUntilChanged().flowOn(Dispatchers.IO)

    private fun read(usage: UsageStatsManager, from: Long, to: Long): Sequence<Pair<Int, String>> {
        val events = runCatching { usage.queryEvents(from, to) }.getOrNull() ?: return emptySequence()
        val e = UsageEvents.Event()
        return generateSequence { if (events.getNextEvent(e)) e.eventType to e.packageName else null }
    }
}
