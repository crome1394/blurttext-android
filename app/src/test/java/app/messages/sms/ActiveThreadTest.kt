package app.messages.sms

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveThreadTest {
    @After
    fun reset() {
        ActiveThread.id = -1L
        ActiveThread.left(ActiveThread.visibleId)
    }

    @Test
    fun leavingTheAppKeepsTheThreadOpenButNotVisible() {
        ActiveThread.id = 4L
        ActiveThread.shown(4L)
        ActiveThread.left(4L)
        assertEquals(4L, ActiveThread.id)
        assertEquals(-1L, ActiveThread.visibleId)
    }

    @Test
    fun aLateExitDoesNotHideTheNextThread() {
        ActiveThread.shown(4L)
        ActiveThread.shown(5L)
        ActiveThread.left(4L)
        assertEquals(5L, ActiveThread.visibleId)
    }
}
