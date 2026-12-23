package org.opencarproject.launcher.core.pure

/**
 * A phone's Android Auto / CarPlay link, from the `status` extra of the receiver app's broadcasts.
 * [pageShown]: the receiver's own screen is in front (or on the launcher's embedded display).
 */
data class PhoneLink(val connected: Boolean = false, val pageShown: Boolean = false) {

    /** The link after a broadcast; statuses about other things leave it as it was. */
    fun after(status: String?): PhoneLink = when (status) {
        "CONNECTED" -> copy(connected = true)
        "DISCONNECT" -> copy(connected = false)
        "MAIN_PAGE_SHOW" -> copy(pageShown = true)
        "MAIN_PAGE_HIDDEN" -> copy(pageShown = false)
        else -> this
    }
}
