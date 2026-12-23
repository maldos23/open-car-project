package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneLinkTest {

    private fun after(vararg statuses: String?) = statuses.fold(PhoneLink()) { link, status -> link.after(status) }

    @Test
    fun connectsOnlyOnceThePhoneIsLinked() {
        assertEquals(PhoneLink(connected = false, pageShown = true), after("MAIN_PAGE_SHOW", "LINK_TYPE_CHANGE", "ENABLE_BT", "ACTION_ZJ_PHONEFOUND"))
        assertEquals(PhoneLink(connected = true, pageShown = true), after("MAIN_PAGE_SHOW", "ACTION_ZJ_PHONEFOUND", "CONNECTED"))
    }

    @Test
    fun staysConnectedWhileTheReceiverIsHidden() {
        assertEquals(PhoneLink(connected = true, pageShown = false), after("MAIN_PAGE_SHOW", "CONNECTED", "MAIN_PAGE_HIDDEN", null))
    }

    @Test
    fun disconnectsAndReconnects() {
        assertEquals(PhoneLink(), after("CONNECTED", "DISCONNECT"))
        assertEquals(PhoneLink(connected = true), after("CONNECTED", "DISCONNECT", "CONNECTED"))
    }
}
