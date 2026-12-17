package pl.mariusz.akomodacja.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.mariusz.akomodacja.Prefs
import pl.mariusz.akomodacja.core.FontSize
import pl.mariusz.akomodacja.core.Passages

private const val RELEASES = "https://github.com/mariusz-blaszczak/akomodacja-android/releases"

@Composable
fun SettingsScreen(prefs: Prefs, onBack: () -> Unit) {
    val context = LocalContext.current
    var font by remember { mutableStateOf(prefs.font) }
    var size by remember { mutableStateOf(prefs.fontSize) }
    fun resize(to: FontSize) {
        size = to
        prefs.fontSize = to
    }

    // The horizontal padding matches the session, so the preview wraps exactly like the real passage.
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        SmallButton("Wróć", onClick = onBack)

        Section("Czcionka")
        PassageFont.entries.forEach { option ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(option == font, role = Role.RadioButton) {
                    font = option
                    prefs.font = option
                },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(option == font, onClick = null)
                Text(option.label, fontSize = 18.sp, fontFamily = option.family)
            }
        }

        Section("Rozmiar")
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallButton("−", Modifier.semantics { contentDescription = "Mniejszy tekst" }, size.canShrink) {
                resize(size.smaller())
            }
            Text(size.label, fontSize = 20.sp)
            SmallButton("+", Modifier.semantics { contentDescription = "Większy tekst" }, size.canGrow) {
                resize(size.larger())
            }
        }

        Section("Podgląd")
        PassageText(Passages.first().text, font, size, Modifier.fillMaxWidth())

        Spacer(Modifier.height(40.dp))
        SmallButton("Pobierz nową wersję") {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES)))
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 20.sp, modifier = Modifier.padding(top = 32.dp, bottom = 12.dp))
}
