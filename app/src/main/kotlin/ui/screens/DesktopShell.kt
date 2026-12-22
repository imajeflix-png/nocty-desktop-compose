package ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import core.state.AppState
import ui.components.LiquidButton
import ui.components.LiquidSlider
import ui.components.LiquidTabBar
import ui.components.LiquidToggle
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ColumnScope

@Composable
fun DesktopShell(appState: AppState) {
    var toggleChecked by remember { mutableStateOf(true) }
    var sliderValue by remember { mutableFloatStateOf(0.58f) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }

    if (showSettings) {
        SettingsScreen(appState, onClose = { showSettings = false })
        return
    }
    if (showLyrics) {
        LyricsScreen(appState)
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(top = 48.dp, start = 32.dp, end = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("NOCTY Desktop Compose", color = Color.White)
        Spacer(Modifier.height(12.dp))
        LiquidButton("Pengaturan", modifier = Modifier.width(150.dp)) { showSettings = true }
        Spacer(Modifier.height(12.dp))
        LiquidButton("Lirik", modifier = Modifier.width(150.dp)) { showLyrics = true }
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiquidButton("Putar", modifier = Modifier.width(110.dp)) {}
            Spacer(Modifier.width(16.dp))
            LiquidToggle(toggleChecked, { toggleChecked = it })
        }
        Spacer(Modifier.height(18.dp))
        LiquidSlider(sliderValue, { sliderValue = it }, modifier = Modifier.width(320.dp))
        Spacer(Modifier.height(18.dp))
        LiquidTabBar(listOf("Now Playing", "Antrean", "Lirik"), selectedTab, { selectedTab = it }, Modifier.width(420.dp))
    }
}
