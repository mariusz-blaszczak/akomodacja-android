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

    @Test fun `counts down from three minutes to zero`() {
        fun shown(now: Long) = minutesAndSeconds(started.secondsLeft(now))
        assertEquals("3:00", shown(1_000))
        assertEquals("2:59", shown(2_000))
        assertEquals("0:09", shown(172_000))
        assertEquals("0:01", shown(180_999))
        assertEquals("0:00", shown(181_000))
        assertEquals("0:00", shown(999_000))
    }

    @Test fun `time spent paused does not count`() {
        val paused = started.pause(61_000)
        assertFalse(paused.isRunning)
        assertEquals(60_000L, paused.elapsed(500_000))

        val resumed = paused.resume(500_000)
        assertFalse(resumed.isFinished(619_999))
        assertTrue(resumed.isFinished(620_000))
    }

    @Test fun `a divergence session lasts five minutes`() {
        val divergence = SessionClock(DIVERGENCE_MILLIS).resume(1_000)
        assertEquals("5:00", minutesAndSeconds(divergence.secondsLeft(1_000)))
        assertFalse(divergence.isFinished(300_999))
        assertTrue(divergence.isFinished(301_000))
        assertEquals(DIVERGENCE_MILLIS, divergence.pause(61_000).durationMillis)
    }

    @Test fun `repeated pause or resume changes nothing`() {
        assertEquals(started, started.resume(50_000))
        val paused = started.pause(61_000)
        assertEquals(paused, paused.pause(90_000))
    }
}
