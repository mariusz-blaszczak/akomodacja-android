package pl.mariusz.akomodacja.ui

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import pl.mariusz.akomodacja.core.FontSize
import pl.mariusz.akomodacja.core.SessionClock

private fun now() = SystemClock.elapsedRealtime()

/** A restored session is always paused: the app was away, so the user was not exercising. */
private val ClockSaver = Saver<SessionClock, Long>(save = { it.elapsed(now()) }, restore = { SessionClock(it) })

@Composable
fun SessionScreen(text: String, font: PassageFont, size: FontSize, onFinished: () -> Unit) {
    var clock by rememberSaveable(stateSaver = ClockSaver) { mutableStateOf(SessionClock().resume(now())) }
    var progress by remember { mutableFloatStateOf(clock.progress(now())) }
    val view = LocalView.current

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { clock = clock.pause(now()) }
    FullScreen()
    DisposableEffect(view, clock.isRunning) {
        view.keepScreenOn = clock.isRunning
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(clock) {
        while (clock.isRunning) {
            progress = clock.progress(now())
            if (clock.isFinished(now())) {
                vibrate(view.context)
                onFinished()
                break
            }
            delay(100)
        }
    }

    Box(Modifier.fillMaxSize()) {
        if (clock.isRunning) {
            PassageText(text, font, size, Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 24.dp))
        } else {
            Centered { BigButton("Wznów") { clock = clock.resume(now()) } }
        }
        ProgressLine({ progress }, Modifier.align(Alignment.TopCenter))
    }
}

/** Pale on purpose, so that it does not draw the eye away from the passage. */
@Composable
private fun ProgressLine(progress: () -> Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(2.dp)) {
        drawRect(Color(0xFFF2F2F2))
        drawRect(Color(0xFFCCCCCC), size = Size(size.width * progress(), size.height))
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
