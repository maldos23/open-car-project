package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForegroundAppTest {

    @Test
    fun lastResumedWins() {
        val events = sequenceOf(1 to "maps", 2 to "maps", 1 to "music", 23 to "music")
        assertEquals("music", ForegroundApp.latest(events, "home"))
    }

    @Test
    fun keepsCurrentWithoutResume() {
        assertEquals("maps", ForegroundApp.latest(sequenceOf(2 to "maps"), "maps"))
        assertNull(ForegroundApp.latest(emptySequence(), null))
    }
}
