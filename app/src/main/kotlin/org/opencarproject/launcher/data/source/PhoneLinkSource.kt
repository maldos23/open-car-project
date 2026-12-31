package org.opencarproject.launcher.data.source

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.opencarproject.launcher.core.pure.PhoneLink
import org.opencarproject.launcher.data.embed.RootAdb

/**
 * Whether a phone is connected by Android Auto or CarPlay through ZLink, the receiver app of
 * head units like the K706, which broadcasts every change of its link.
 * ponytail: ZLink only; other receivers need their own signal (none verified yet).
 */
object PhoneLinkSource {

    const val ZLINK = "com.zjinnova.zlink"

    // ZLink uses its package name as the action too.
    private const val ACTION = ZLINK

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val link = MutableStateFlow(PhoneLink())

    private val _projecting = MutableStateFlow(false)
    /** A phone is connected and this device can show it inside the home screen. */
    val projecting: StateFlow<Boolean> = _projecting.asStateFlow()

    /** Home shows the phone's screen now, or did when another app came to the front; set by the home screen. */
    val shownOnHome = MutableStateFlow(false)

    private var started = false

    /** Starts listening for the whole process life; idempotent. */
    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                link.value = link.value.after(intent.getStringExtra("status"))
            }
        }
        // Sent by another app, so the receiver must be exported.
        ContextCompat.registerReceiver(app, receiver, IntentFilter(ACTION), ContextCompat.RECEIVER_EXPORTED)
        // A phone connected before this process started: the firmware mirrors the link in a property.
        if (systemProperty("sys.qf.carplay.connect") == "true") link.value = PhoneLink(connected = true)
        scope.launch {
            link.distinctUntilChangedBy { it.connected }.collectLatest { current ->
                MediaSessionSource.onPhoneLink(current.connected)
                // Without root adb the receiver can't be embedded: it keeps its own full screen.
                _projecting.value = current.connected && withContext(Dispatchers.IO) { RootAdb.available(app) }
                // Connected from the receiver's full screen: Home comes forward and takes it in.
                // Over any other app nothing moves; the phone is there on the next Home.
                if (_projecting.value && current.pageShown) goHome(app)
            }
        }
    }

    private fun goHome(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(context.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
