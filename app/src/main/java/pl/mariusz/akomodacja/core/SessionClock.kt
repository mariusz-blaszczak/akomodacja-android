package pl.mariusz.akomodacja.core

const val ACCOMMODATION_MILLIS = 3 * 60 * 1000L
const val DIVERGENCE_MILLIS = 5 * 60 * 1000L

/** Measures one session. Times come from a monotonic clock, so changing the phone's time has no effect. */
data class SessionClock(
    val durationMillis: Long = ACCOMMODATION_MILLIS,
    private val elapsedBefore: Long = 0,
    private val runningSince: Long? = null,
) {
    val isRunning: Boolean get() = runningSince != null

    fun elapsed(now: Long): Long =
        (elapsedBefore + (runningSince?.let { now - it } ?: 0)).coerceIn(0, durationMillis)

    /** Whole seconds left, rounded up, so the countdown starts at the full duration and reaches 0 only at the end. */
    fun secondsLeft(now: Long): Int = ((durationMillis - elapsed(now) + 999) / 1000).toInt()

    fun isFinished(now: Long): Boolean = elapsed(now) == durationMillis

    fun pause(now: Long) = SessionClock(durationMillis, elapsed(now))

    fun resume(now: Long) = if (isRunning) this else copy(runningSince = now)
}

fun minutesAndSeconds(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
