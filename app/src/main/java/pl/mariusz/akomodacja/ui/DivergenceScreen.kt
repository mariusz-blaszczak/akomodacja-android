package pl.mariusz.akomodacja.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.mariusz.akomodacja.core.DIVERGENCE_MILLIS
import pl.mariusz.akomodacja.core.minutesAndSeconds

private const val MIN_ZOOM = 0.1f
private const val MAX_ZOOM = 5f

/** Barely there, so the time does not draw the eye away from the target pair. */
private val Faint = Color(0xFFBDBDBD)

/**
 * A divergence session: the target pair in the middle of the screen, in landscape, and the time left
 * small in the lower left corner. Pinching scales the pair, so the targets grow and their centres move
 * apart, the way pinch-zoom does in a browser. There is no pause button: leaving the app pauses the
 * session, and coming back carries on.
 */
@Composable
fun DivergenceScreen(onFinished: () -> Unit) {
    Landscape()
    val timer = rememberSessionTimer(DIVERGENCE_MILLIS, resumeOnReturn = true, onFinished)
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectTransformGestures { _, _, change, _ -> zoom = (zoom * change).coerceIn(MIN_ZOOM, MAX_ZOOM) }
        },
        contentAlignment = Alignment.Center,
    ) {
        TargetPair(Modifier.graphicsLayer { scaleX = zoom; scaleY = zoom })
        Text(
            minutesAndSeconds(timer.secondsLeft),
            Modifier.align(Alignment.BottomStart).padding(12.dp),
            color = Faint,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun Landscape() {
    val activity = LocalView.current.context as Activity
    DisposableEffect(activity) {
        val before = activity.requestedOrientation
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { activity.requestedOrientation = before }
    }
}

/** Two 210-unit targets side by side, one unit per dp at zoom 1. */
@Composable
private fun TargetPair(modifier: Modifier) = Canvas(modifier.size(420.dp, 210.dp)) {
    val unit = size.height / 210f
    target(left = 0f, starShift = -5f, unit)
    target(left = 210f, starShift = 5f, unit)
}

/** Star corners relative to the target's centre. */
private val Star = listOf(0 to 24, 31 to 74, 81 to 105, 31 to 136, 0 to 186, -31 to 136, -81 to 105, -31 to 74)

/** Rings around the centre, and a star moved [starShift] units sideways, outward on each target. */
private fun DrawScope.target(left: Float, starShift: Float, unit: Float) {
    fun point(x: Float, y: Float) = Offset((left + x) * unit, y * unit)
    val centre = point(105f, 105f)
    drawCircle(Color.Black, 101 * unit, centre, style = Stroke(8 * unit))
    for (radius in listOf(3, 11, 19, 27)) drawCircle(Color.Black, radius * unit, centre, style = Stroke(4 * unit))

    val star = Path()
    Star.forEachIndexed { i, (dx, y) ->
        val p = point(105 + starShift + dx, y.toFloat())
        if (i == 0) star.moveTo(p.x, p.y) else star.lineTo(p.x, p.y)
    }
    star.close()
    drawPath(star, Color.Black, style = Stroke(5 * unit))
}
