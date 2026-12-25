package org.opencarproject.launcher.data.source

import android.content.Context
import org.opencarproject.launcher.data.embed.RootAdb
import java.util.concurrent.TimeUnit

/** One-off root commands on rooted head units. */
object RootShell {

    /** Long enough for the driver to answer the root manager's prompt. */
    private const val TIMEOUT_S = 30L

    /** Runs [command] as root through `su` or, without it, the root adb some units have. Blocking I/O. */
    fun run(context: Context, command: String): Boolean = su(command) || adb(context, command)

    private fun su(command: String): Boolean = runCatching {
        val process = ProcessBuilder("su", "-c", command).redirectErrorStream(true).start()
        try {
            process.waitFor(TIMEOUT_S, TimeUnit.SECONDS) && process.exitValue() == 0
        } finally {
            process.destroy()
        }
    }.getOrDefault(false)

    private fun adb(context: Context, command: String): Boolean =
        runCatching { RootAdb.connect(context, this).shell(command).exitCode == 0 }.getOrDefault(false)
            .also { RootAdb.reset(this) }
}
