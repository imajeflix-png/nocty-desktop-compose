package ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import core.state.AppState
import ui.components.LiquidButton
import ui.components.LiquidSlider
import ui.components.LiquidTabBar
import ui.components.LiquidToggle
import ui.theme.liquidGlass
import ui.theme.LiquidGlassSpec

private val categories = listOf(
    "Umum & Akun",
    "Audio & Pemutaran",
    "Tampilan & Performa",
    "Dynamic Island",
    "Penyimpanan & Tentang"
)

@Composable
fun SettingsScreen(appState: AppState, onClose: () -> Unit = {}) {
    var selectedCategory by remember { mutableStateOf(0) }
    Row(
        Modifier.fillMaxSize().padding(24.dp).liquidGlass(RoundedCornerShape(24.dp))
    ) {
        SettingsSidebar(selectedCategory) { selectedCategory = it }
        Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 28.dp, vertical = 22.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(categories[selectedCategory], color = Color.White, fontSize = 26.sp)
                LiquidButton("Selesai", Modifier.width(86.dp), onClick = onClose)
            }
            Spacer(Modifier.height(18.dp))
            Box(Modifier.verticalScroll(rememberScrollState()).weight(1f)) {
                when (selectedCategory) {
                    0 -> GeneralSettings(appState)
                    1 -> AudioSettings(appState)
                    2 -> AppearanceSettings(appState)
                    3 -> DynamicIslandSettings(appState)
                    else -> StorageSettings(appState)
                }
            }
        }
    }
}

@Composable
private fun SettingsSidebar(selected: Int, onSelect: (Int) -> Unit) {
    Column(
        Modifier.width(220.dp).fillMaxHeight()
            .background(Color.White.copy(alpha = 0.035f))
            .padding(12.dp)
    ) {
        categories.forEachIndexed { index, label ->
            val active = index == selected
            Box(
                Modifier.fillMaxWidth().height(42.dp).padding(vertical = 2.dp)
                    .then(
                        if (active) Modifier.liquidGlass(RoundedCornerShape(14.dp), LiquidGlassSpec(tint = Color(0x33FFFFFF)))
                        else Modifier
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(label, color = if (active) Color.White else Color.White.copy(alpha = 0.68f), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().liquidGlass(RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(title, color = Color.White, fontSize = 15.sp)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SettingRow(label: String, control: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(54.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White.copy(alpha = 0.84f), fontSize = 13.sp)
        control()
    }
}

@Composable
private fun GeneralSettings(appState: AppState) {
    SettingsCard("Akun & Koneksi") {
        SettingRow("Tampilkan status Now Playing") { LiquidToggle(appState.settings.showNowPlayingToFriends, { appState.updateSettings { it.copy(showNowPlayingToFriends = it.showNowPlayingToFriends.not()) } }) }
        SettingRow("Ruang Twin publik") { LiquidToggle(appState.settings.defaultTwinRoomPublic, { appState.updateSettings { it.copy(defaultTwinRoomPublic = it.defaultTwinRoomPublic.not()) } }) }
        SettingRow("Mode Snitch") { LiquidToggle(appState.settings.snitchModeEnabled, { appState.updateSettings { it.copy(snitchModeEnabled = it.snitchModeEnabled.not()) } }) }
        SettingRow("Profil sosial publik") { LiquidToggle(appState.settings.isSocialProfilePublic, { appState.updateSettings { it.copy(isSocialProfilePublic = it.isSocialProfilePublic.not()) } }) }
    }
}

@Composable
private fun AudioSettings(appState: AppState) {
    SettingsCard("Audio & Pemutaran") {
        LiquidTabBar(listOf("Mati", "Gapless", "Crossfade", "Automix", "Echo"), 3, { _ -> }, Modifier.fillMaxWidth())
        SettingRow("Gapless Playback") { LiquidToggle(appState.settings.gaplessPlayback, { appState.updateSettings { it.copy(gaplessPlayback = it.gaplessPlayback.not()) } }) }
        SettingRow("Normalisasi Volume") { LiquidToggle(appState.settings.volumeNormalization, { appState.updateSettings { it.copy(volumeNormalization = it.volumeNormalization.not()) } }) }
        SettingRow("Pitch Lock") { LiquidToggle(appState.settings.defaultPitchLock, { appState.updateSettings { it.copy(defaultPitchLock = it.defaultPitchLock.not()) } }) }
    }
}

@Composable
private fun AppearanceSettings(appState: AppState) {
    SettingsCard("Tampilan & Performa") {
        LiquidTabBar(listOf("Ikuti Sistem", "Gelap", "Terang"), 1, { _ -> }, Modifier.fillMaxWidth())
        LiquidSlider(appState.settings.glassIntensity / 1.5f, { _ -> }, Modifier.fillMaxWidth().height(32.dp))
        SettingRow("Animasi Critters") { LiquidToggle(appState.settings.crittersAnimationEnabled, { appState.updateSettings { it.copy(crittersAnimationEnabled = it.crittersAnimationEnabled.not()) } }) }
    }
}

@Composable
private fun DynamicIslandSettings(appState: AppState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f)) {
            SettingsCard("Tampilan & Bentuk") {
                LiquidTabBar(listOf("OLED", "Kaca Asap"), if (appState.settings.dynamicIslandMaterial == "oled_black") 0 else 1, { }, Modifier.fillMaxWidth())
                LiquidTabBar(listOf("Ringkas", "1 Baris Lirik", "Tersembunyi"), 0, { }, Modifier.fillMaxWidth())
                LiquidTabBar(listOf("Menempel", "Mengambang"), if (appState.settings.dynamicIslandShape == "menempel") 0 else 1, { }, Modifier.fillMaxWidth())
                LiquidTabBar(listOf("Kecil", "Sedang", "Besar"), 1, { }, Modifier.fillMaxWidth())
            }
        }
        Column(Modifier.weight(1f)) {
            SettingsCard("Gerak & Perilaku") {
                LiquidTabBar(listOf("Pelan", "Normal", "Cepat"), 1, { }, Modifier.fillMaxWidth())
                LiquidSlider(appState.settings.dynamicIslandCloseDelayMs / 300f, { }, Modifier.fillMaxWidth().height(32.dp))
                SettingRow("Sembunyikan saat dijeda") { LiquidToggle(appState.settings.dynamicIslandHideWhenPaused, { appState.updateSettings { it.copy(dynamicIslandHideWhenPaused = it.dynamicIslandHideWhenPaused.not()) } }) }
                SettingRow("Tampil hanya saat memutar") { LiquidToggle(appState.settings.dynamicIslandShowOnlyWhenPlaying, { appState.updateSettings { it.copy(dynamicIslandShowOnlyWhenPlaying = it.dynamicIslandShowOnlyWhenPlaying.not()) } }) }
                SettingRow("Notifikasi lagu berganti") { LiquidToggle(appState.settings.dynamicIslandTrackNotification, { appState.updateSettings { it.copy(dynamicIslandTrackNotification = it.dynamicIslandTrackNotification.not()) } }) }
            }
        }
    }
}

@Composable
private fun StorageSettings(appState: AppState) {
    SettingsCard("Penyimpanan & Tentang") {
        SettingRow("Bersihkan cache audio") { LiquidButton("Bersihkan", Modifier.width(96.dp), onClick = {}) }
        SettingRow("Eviction otomatis") { LiquidToggle(appState.settings.smartAutoEvictEnabled, { appState.updateSettings { it.copy(smartAutoEvictEnabled = it.smartAutoEvictEnabled.not()) } }) }
    }
}
