import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import core.state.AppState
import ui.components.CustomTitleBar
import ui.screens.DesktopShell

private val NoctyDarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color(0xFF0A0A0E),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF0A0A0E),
    background = Color(0xFF09090D),
    onBackground = Color.White,
    surface = Color(0xFF121217),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1C1C23),
    onSurfaceVariant = Color(0xFFB4B4BD),
    outline = Color(0x28FFFFFF)
)

fun main() = application {
    val appState = remember { AppState() }
    val windowState = rememberWindowState(size = DpSize(1280.dp, 800.dp))
    Window(
        onCloseRequest = ::exitApplication,
        title = "NOCTY",
        state = windowState,
        undecorated = true,
        transparent = false
    ) {
        MaterialTheme(colorScheme = NoctyDarkColors) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                WindowDraggableArea {
                    Box(Modifier.fillMaxSize().background(Color(0xFF09090D))) {
                        DesktopShell(appState)
                        Box(Modifier.align(Alignment.TopCenter)) {
                            CustomTitleBar(windowState, onClose = ::exitApplication)
                        }
                    }
                }
            }
        }
    }
    if (appState.settings.floatingDynamicIslandEnabled) {
        Window(
            onCloseRequest = {},
            title = "",
            undecorated = true,
            transparent = true,
            alwaysOnTop = true,
            state = rememberWindowState(size = DpSize(680.dp, 260.dp))
        ) {
            ui.island.IslandOverlay(appState)
        }
    }
}
