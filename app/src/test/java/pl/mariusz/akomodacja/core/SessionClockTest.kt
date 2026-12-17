package pl.mariusz.akomodacja.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionClockTest {
    private val started = SessionClock().resume(1_000)

    @Test fun `finishes after exactly three minutes`() {
        assertFalse(started.isFinished(180_999))
        assertTrue(started.isFinished(181_000))
    }

    @Test fun `progress grows evenly and never exceeds one`() {
        assertEquals(0f, started.progress(1_000), 0f)
        assertEquals(0.5f, started.progress(91_000), 0.0001f)
        assertEquals(1f, started.progress(999_000), 0f)
    }

    @Test fun `time spent paused does not count`() {
        val paused = started.pause(61_000)
        assertFalse(paused.isRunning)
        assertEquals(60_000L, paused.elapsed(500_000))

        val resumed = paused.resume(500_000)
        assertFalse(resumed.isFinished(619_999))
        assertTrue(resumed.isFinished(620_000))
    }

    @Test fun `repeated pause or resume changes nothing`() {
        assertEquals(started, started.resume(50_000))
        val paused = started.pause(61_000)
        assertEquals(paused, paused.pause(90_000))
    }
}
