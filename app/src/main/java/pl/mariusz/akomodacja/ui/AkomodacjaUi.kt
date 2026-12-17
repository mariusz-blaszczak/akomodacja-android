package pl.mariusz.akomodacja.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.mariusz.akomodacja.Prefs
import pl.mariusz.akomodacja.core.Passages

private enum class Screen { Home, Session, Done, Settings }

@Composable
fun AkomodacjaUi(prefs: Prefs) = AkomodacjaTheme {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    var passage by rememberSaveable { mutableIntStateOf(0) }
    val goHome = { screen = Screen.Home }
    val startSession = {
        passage = prefs.takePassage()
        screen = Screen.Session
    }

    BackHandler(enabled = screen != Screen.Home, onBack = goHome)
    Box(Modifier.fillMaxSize().background(Color.White)) {
        when (screen) {
            Screen.Home -> Centered {
                BigButton("Start", onClick = startSession)
                SmallButton("Ustawienia") { screen = Screen.Settings }
            }
            Screen.Session -> SessionScreen(
                text = Passages[passage].text,
                font = prefs.font,
                size = prefs.fontSize,
                onFinished = { screen = Screen.Done },
            )
            Screen.Done -> Centered {
                Text("Gotowe", fontSize = 32.sp)
                BigButton("Jeszcze raz", onClick = startSession)
                SmallButton("Wróć", onClick = goHome)
            }
            Screen.Settings -> SettingsScreen(prefs, onBack = goHome)
        }
    }
}

@Composable
fun Centered(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().safeDrawingPadding(),
    verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
    horizontalAlignment = Alignment.CenterHorizontally,
    content = content,
)
