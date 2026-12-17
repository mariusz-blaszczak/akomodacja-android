package pl.mariusz.akomodacja

import android.content.Context
import androidx.core.content.edit
import pl.mariusz.akomodacja.core.FontSize
import pl.mariusz.akomodacja.core.Passages
import pl.mariusz.akomodacja.ui.PassageFont

class Prefs(context: Context) {
    private val p = context.getSharedPreferences("akomodacja", Context.MODE_PRIVATE)

    var font: PassageFont
        get() = p.getString("font", null).let { name -> PassageFont.entries.find { it.name == name } }
            ?: PassageFont.Roboto
        set(v) = p.edit { putString("font", v.name) }

    var fontSize: FontSize
        get() = FontSize.of(p.getInt("fontHalfPoints", FontSize.Default.halfPoints))
        set(v) = p.edit { putInt("fontHalfPoints", v.halfPoints) }

    /** Index of the passage for a new session. Each call moves on to the next one, then starts over. */
    fun takePassage(): Int {
        val index = p.getInt("nextPassage", 0).mod(Passages.size)
        p.edit { putInt("nextPassage", index + 1) }
        return index
    }
}
