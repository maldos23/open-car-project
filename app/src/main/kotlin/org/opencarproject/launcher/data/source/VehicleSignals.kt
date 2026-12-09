package org.opencarproject.launcher.data.source

import android.annotation.SuppressLint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Car signals the head unit's MCU reports from its wires: headlights (ILL) and reverse. The QF
 * firmware mirrors them in system properties and broadcasts nothing for the headlights, so they
 * are polled. Turn signals and P/N/D don't reach this head unit (no CAN data for them).
 * ponytail: 500 ms polling of two properties; switch to a vendor callback if one ever exposes them.
 */
object VehicleSignals {

    data class State(val headlights: Boolean = false, val reverse: Boolean = false)

    fun observe(): Flow<State> = flow {
        while (true) {
            emit(
                State(
                    headlights = systemProperty("sys.qf.vehicle.headlight_state") == "true",
                    reverse = systemProperty("sys.qf.backcar_state") == "true",
                ),
            )
            delay(500)
        }
    }.distinctUntilChanged().flowOn(Dispatchers.IO)
}

/** `android.os.SystemProperties.get`, hidden API; null when unreadable. */
@SuppressLint("PrivateApi")
internal fun systemProperty(name: String): String? = runCatching {
    Class.forName("android.os.SystemProperties").getMethod("get", String::class.java).invoke(null, name) as String
}.getOrNull()
