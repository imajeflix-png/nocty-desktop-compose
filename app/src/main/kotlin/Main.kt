import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ui.components.CustomTitleBar
import ui.screens.DesktopShell
import core.state.AppState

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
        MaterialTheme {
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
