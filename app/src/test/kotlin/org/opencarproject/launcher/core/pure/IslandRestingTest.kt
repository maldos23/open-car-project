package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.PI

class IslandRestingTest {

    @Test fun callBeatsRouteBeatsMusicBeatsNotification() {
        assertEquals(IslandIndicator.CALL, IslandResting.pick("call", "turn", "song", "msg", emptySet()))
        assertEquals(IslandIndicator.ROUTE, IslandResting.pick(null, "turn", "song", "msg", emptySet()))
        assertEquals(IslandIndicator.MEDIA, IslandResting.pick(null, null, "song", "msg", emptySet()))
        assertEquals(IslandIndicator.NOTIFICATION, IslandResting.pick(null, null, null, "msg", emptySet()))
        assertNull(IslandResting.pick(null, null, null, null, emptySet()))
    }

    @Test fun swipedAwayGivesWayToTheNext() {
        assertEquals(IslandIndicator.NOTIFICATION, IslandResting.pick(null, null, "song", "msg", setOf("song")))
        assertEquals(IslandIndicator.NOTIFICATION, IslandResting.pick(null, "turn", "song", "msg", setOf("turn", "song")))
        assertNull(IslandResting.pick(null, null, null, "msg", setOf("msg")))
    }

    @Test fun audioBarsStayInRangeAndLoop() {
        for (i in 0..3) {
            for (step in 0..100) {
                val t = (2 * PI * step / 100).toFloat()
                val level = AudioBarsMath.level(t, i)
                assert(level in 0f..1f) { "bar $i at $t = $level" }
            }
            assertEquals(AudioBarsMath.level(0f, i), AudioBarsMath.level((2 * PI).toFloat(), i), 1e-4f)
        }
    }
}
