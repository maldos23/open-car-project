package org.opencarproject.launcher.core.pure

import org.junit.Assert.assertEquals
import org.junit.Test

class ServiceListTest {

    @Test
    fun `other services stay on`() = assertEquals("a.b/.C:x.y/x.y.Nav", ServiceList.add("a.b/.C", "x.y/x.y.Nav"))

    @Test
    fun `adding twice changes nothing`() = assertEquals("x.y/.N", ServiceList.add("x.y/.N", "x.y/.N"))

    @Test
    fun `an empty or missing list holds only the new one`() {
        assertEquals("x.y/.N", ServiceList.add(null, "x.y/.N"))
        assertEquals("x.y/.N", ServiceList.add("null", "x.y/.N"))
    }

    @Test
    fun `text that could escape the shell command is dropped`() =
        assertEquals("x.y/.N", ServiceList.add("a/b'; reboot; '", "x.y/.N"))
}
