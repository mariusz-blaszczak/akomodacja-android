package pl.mariusz.akomodacja.ui

import android.util.DisplayMetrics
import androidx.annotation.FontRes
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import pl.mariusz.akomodacja.R
import pl.mariusz.akomodacja.core.FontSize
import pl.mariusz.akomodacja.core.trustedDpi

enum class PassageFont(val label: String, @FontRes resId: Int) {
    Roboto("Roboto", R.font.roboto),
    NotoSerif("Noto Serif", R.font.noto_serif),
    RobotoMono("Roboto Mono", R.font.roboto_mono);

    val family = FontFamily(Font(resId))
}

/** The near target. Its size is physical and ignores the system font scale, which would change the exercise. */
@Composable
fun PassageText(text: String, font: PassageFont, size: FontSize, modifier: Modifier = Modifier) {
    val metrics = LocalContext.current.resources.displayMetrics
    val pixels = size.toPixels(trustedDpi(metrics.ydpi, DisplayMetrics.DENSITY_DEVICE_STABLE))
    val style = with(LocalDensity.current) {
        TextStyle(
            color = Color.Black,
            fontFamily = font.family,
            fontSize = pixels.toSp(),
            lineHeight = (pixels * 1.4f).toSp(),
        )
    }
    BasicText(text, modifier, style)
}
