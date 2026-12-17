package pl.mariusz.akomodacja.ui

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
fun SessionScreen(text: String, font: PassageFont, size: FontSize, onFinished: () -> Unit) =
    TimedSession(ACCOMMODATION_MILLIS, onFinished) {
        Spacer(Modifier.fillMaxHeight(0.25f))
        PassageText(text, font, size, Modifier.fillMaxWidth())
        Spacer(Modifier.weight(1f))
    }

/**
 * Full screen, kept awake while running, with the time left in the lower left corner and a pause
 * button in the lower right. [content] fills the space above them.
 */
@Composable
fun TimedSession(durationMillis: Long, onFinished: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    var clock by rememberSaveable(stateSaver = ClockSaver) { mutableStateOf(SessionClock(durationMillis).resume(now())) }
    var secondsLeft by remember { mutableIntStateOf(clock.secondsLeft(now())) }
    val view = LocalView.current

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { clock = clock.pause(now()) }
    FullScreen()
    DisposableEffect(view, clock.isRunning) {
        view.keepScreenOn = clock.isRunning
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(clock) {
        while (clock.isRunning) {
            secondsLeft = clock.secondsLeft(now())
            if (clock.isFinished(now())) {
                vibrate(view.context)
                onFinished()
                break
            }
            delay(100)
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        content()
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(minutesAndSeconds(secondsLeft), color = Quiet, fontSize = 16.sp)
            TextButton({ clock = if (clock.isRunning) clock.pause(now()) else clock.resume(now()) }) {
                Text(if (clock.isRunning) "Pauza" else "Wznów", color = Quiet, fontSize = 16.sp)
            }
        }
    }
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
