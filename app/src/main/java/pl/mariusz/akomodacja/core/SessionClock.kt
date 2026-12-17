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

    fun progress(now: Long): Float = elapsed(now).toFloat() / SESSION_MILLIS

    fun isFinished(now: Long): Boolean = elapsed(now) == SESSION_MILLIS

    fun pause(now: Long) = SessionClock(elapsed(now))

    fun resume(now: Long) = if (isRunning) this else copy(runningSince = now)
}
