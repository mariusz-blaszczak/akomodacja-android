package pl.mariusz.akomodacja.ui

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.IntState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import pl.mariusz.akomodacja.core.ACCOMMODATION_MILLIS
import pl.mariusz.akomodacja.core.FontSize
import pl.mariusz.akomodacja.core.SessionClock
import pl.mariusz.akomodacja.core.minutesAndSeconds

/** Readable, but fainter than the passage. */
private val Quiet = Color(0xFF757575)

private fun now() = SystemClock.elapsedRealtime()

/** A restored session is always paused: the app was away, so the user was not exercising. */
private val ClockSaver = Saver<SessionClock, LongArray>(
    save = { longArrayOf(it.durationMillis, it.elapsed(now())) },
    restore = { SessionClock(it[0], it[1]) },
)

@Composable
fun SessionScreen(text: String, font: PassageFont, size: FontSize, onFinished: () -> Unit) {
    val timer = rememberSessionTimer(ACCOMMODATION_MILLIS, resumeOnReturn = false, onFinished)
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Spacer(Modifier.fillMaxHeight(0.25f))
        PassageText(text, font, size, Modifier.fillMaxWidth())
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(minutesAndSeconds(timer.secondsLeft), color = Quiet, fontSize = 16.sp)
            TextButton(timer::toggle) {
                Text(if (timer.isRunning) "Pauza" else "Wznów", color = Quiet, fontSize = 16.sp)
            }
        }
    }
}

/** The running session's clock, as a screen shows and controls it. */
class SessionTimer(private val clock: MutableState<SessionClock>, private val left: IntState) {
    val secondsLeft: Int get() = left.intValue
    val isRunning: Boolean get() = clock.value.isRunning
    fun toggle() {
        val current = clock.value
        clock.value = if (current.isRunning) current.pause(now()) else current.resume(now())
    }
}

/**
 * Starts a session of [durationMillis]: full screen, kept awake while running, paused while the app
 * is away. With [resumeOnReturn], it carries on by itself when the user comes back, for screens with
 * no resume button.
 */
@Composable
fun rememberSessionTimer(durationMillis: Long, resumeOnReturn: Boolean, onFinished: () -> Unit): SessionTimer {
    val clock = rememberSaveable(stateSaver = ClockSaver) { mutableStateOf(SessionClock(durationMillis).resume(now())) }
    val left = remember { mutableIntStateOf(clock.value.secondsLeft(now())) }
    val view = LocalView.current

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { clock.value = clock.value.pause(now()) }
    if (resumeOnReturn) LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { clock.value = clock.value.resume(now()) }
    FullScreen()
    val running = clock.value
    DisposableEffect(view, running.isRunning) {
        view.keepScreenOn = running.isRunning
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(running) {
        while (running.isRunning) {
            left.intValue = running.secondsLeft(now())
            if (running.isFinished(now())) {
                vibrate(view.context)
                onFinished()
                break
            }
            delay(100)
        }
    }
    return remember(clock, left) { SessionTimer(clock, left) }
}

@Composable
private fun FullScreen() {
    val view = LocalView.current
    val bars = remember(view) {
        WindowCompat.getInsetsController((view.context as Activity).window, view).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { bars.hide(WindowInsetsCompat.Type.systemBars()) }
    DisposableEffect(bars) {
        onDispose { bars.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

private fun vibrate(context: Context) {
    context.getSystemService(Vibrator::class.java)
        ?.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE))
}
