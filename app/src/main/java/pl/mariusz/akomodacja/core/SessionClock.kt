package pl.mariusz.akomodacja.core

const val SESSION_MILLIS = 3 * 60 * 1000L

/** Measures one session. Times come from a monotonic clock, so changing the phone's time has no effect. */
data class SessionClock(
    private val elapsedBefore: Long = 0,
    private val runningSince: Long? = null,
) {
    val isRunning: Boolean get() = runningSince != null

    fun elapsed(now: Long): Long =
        (elapsedBefore + (runningSince?.let { now - it } ?: 0)).coerceIn(0, SESSION_MILLIS)

    /** Whole seconds left, rounded up, so the countdown starts at 180 and reaches 0 only at the end. */
    fun secondsLeft(now: Long): Int = ((SESSION_MILLIS - elapsed(now) + 999) / 1000).toInt()

    fun isFinished(now: Long): Boolean = elapsed(now) == SESSION_MILLIS

    fun pause(now: Long) = SessionClock(elapsed(now))

    fun resume(now: Long) = if (isRunning) this else copy(runningSince = now)
}

fun minutesAndSeconds(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
