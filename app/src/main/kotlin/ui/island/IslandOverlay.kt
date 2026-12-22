package ui.island

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import core.state.AppState
import platform.Win32WindowHelper
import java.awt.KeyboardFocusManager
import javax.swing.SwingUtilities

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun IslandOverlay(appState: AppState) {
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        SwingUtilities.invokeLater {
            val window = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
                ?: java.awt.Window.getWindows().firstOrNull { it.isShowing }
            if (window != null) {
                Win32WindowHelper.setClickThrough(window, !expanded)
                Win32WindowHelper.setAlwaysOnTop(window, true)
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .onPointerEvent(PointerEventType.Enter) { expanded = true }
            .onPointerEvent(PointerEventType.Exit) { expanded = false },
        contentAlignment = Alignment.TopCenter
    ) {
        DynamicIsland(
            shapeMode = if (
                appState.settings.dynamicIslandShape == "menempel" ||
                appState.settings.dynamicIslandModel == "concave_notch"
            ) IslandShapeMode.Notch else IslandShapeMode.Island,
            expanded = expanded
        ) {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                Text(appState.activeTrack?.title ?: "NOCTY", color = Color.White, fontSize = 12.sp)
                if (appState.lyrics.isNotEmpty() && appState.activeLyricIndex >= 0) {
                    Text(appState.lyrics.getOrNull(appState.activeLyricIndex)?.text ?: "", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
                }
            }
        }
    }
}
