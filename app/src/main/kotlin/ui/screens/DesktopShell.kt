package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import core.data.LyricLine
import core.data.Track
import core.data.parseLrc
import core.state.AppState
import ui.theme.LiquidGlassSpec
import ui.theme.liquidGlass

private data class DemoAlbum(val title: String, val artist: String, val year: String)

private val demoTracks = listOf(
    Track("everything-u-are", "everything u are", "Hindia", durationSec = 226),
    Track("teh-hijau", "Teh Hijau", "Tulus", durationSec = 206),
    Track("di-akhir-perang", "Di Akhir Perang", "Nadin Amizah", durationSec = 248),
    Track("lebih-beruntung-sedikit", "Lebih Beruntung Sedikit", "Bernadya", durationSec = 238),
    Track("cincin", "Cincin", "Hindia", durationSec = 214),
    Track("jatuh-suka", "Jatuh Suka", "Tulus", durationSec = 231)
)

private val demoAlbums = listOf(
    DemoAlbum("Doves: '25 on Blank Canvas...", "Hindia", "2025"),
    DemoAlbum("Teh Hijau", "Tulus", "2023"),
    DemoAlbum("Untuk Dunia, Cinta, dan...", "Nadin Amizah", "2023"),
    DemoAlbum("Lebih Beruntung Sedikit", "Bernadya", "2024")
)

private val demoLrc = """
    [00:08.00]Langit malam menunggu
    [00:24.00]Satu cerita yang belum selesai
    [00:42.00]Segala hal yang kita simpan
    [01:03.00]Jadi lebih dekat dari tadi
    [01:24.00]Tetaplah di sini sebentar
""".trimIndent()

@Composable
fun DesktopShell(appState: AppState) {
    var showSettings by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var rightPanelOpen by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (appState.queue.isEmpty() && appState.activeTrack == null && appState.lyrics.isEmpty()) {
            appState.replaceQueue(demoTracks)
            appState.lyrics = parseLrc(demoLrc)
            appState.playTrack(demoTracks.first())
        }
    }

    if (showSettings) {
        SettingsScreen(appState) { showSettings = false }
        return
    }
    if (showLyrics) {
        LyricsScreen(appState)
        return
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF09090D)).padding(top = 40.dp)) {
        Row(Modifier.fillMaxSize().padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) {
            Sidebar(appState, onSettings = { showSettings = true })
            CenterFeed(appState, onOpenLyrics = { showLyrics = true })
            if (rightPanelOpen) {
                RightPanel(appState, onClose = { rightPanelOpen = false }, onOpenLyrics = { showLyrics = true })
            }
        }
        FloatingPlayer(appState, rightPanelOpen = rightPanelOpen, onToggleRight = { rightPanelOpen = !rightPanelOpen }, onOpenLyrics = { showLyrics = true })
    }
}

@Composable
private fun Sidebar(appState: AppState, onSettings: () -> Unit) {
    Column(
        Modifier.width(215.dp).fillMaxHeight().clip(RoundedCornerShape(22.dp))
            .liquidGlass(RoundedCornerShape(22.dp), LiquidGlassSpec(tint = Color(0xD9101015)))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Text("N", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Text("NOCTY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(18.dp))
        NavItem(Icons.Default.Home, "Home", true)
        NavItem(Icons.Default.Search, "Search", false)
        NavItem(Icons.Default.LibraryMusic, "Library", false)
        Spacer(Modifier.height(16.dp))
        Text("Playlists", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        PlaylistRow(Icons.Default.Favorite, "Liked Songs")
        PlaylistRow(Icons.Default.PlayArrow, "Indie Indonesia")
        PlaylistRow(Icons.Default.Lyrics, "Sore & Senja")
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.045f)).border(1.dp, Color(0x1EFFFFFF), RoundedCornerShape(16.dp))
                .padding(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(34.dp).background(Color(0xFF2A2A33), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("Pendengar NO...", color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Akun & Follow", color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp)
            }
            IconButton(onClick = onSettings, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Settings, "Pengaturan", tint = Color.White, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun NavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean) {
    Row(
        Modifier.fillMaxWidth().height(38.dp).clip(RoundedCornerShape(12.dp))
            .background(if (active) Color.White.copy(alpha = 0.11f) else Color.Transparent)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (active) Color.White else Color.White.copy(alpha = 0.68f), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, color = if (active) Color.White else Color.White.copy(alpha = 0.68f), fontSize = 13.sp)
    }
}

@Composable
private fun PlaylistRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(Modifier.fillMaxWidth().height(32.dp).padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.62f), modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
    }
}

@Composable
private fun RowScope.CenterFeed(appState: AppState, onOpenLyrics: () -> Unit) {
    val moods = listOf("Santai", "Fokus", "Galau", "Energi", "Malam", "Indie")
    Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 10.dp)) {
        Row(Modifier.fillMaxWidth().height(54.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            IconButton(onClick = {}) { Icon(Icons.Default.ArrowForward, null, tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.width(360.dp).height(38.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f)).border(1.dp, Color(0x26FFFFFF), CircleShape)
                    .padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = Color.White.copy(alpha = 0.62f), modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text("Cari lagu, artis, atau album...", color = Color.White.copy(alpha = 0.48f), fontSize = 12.sp)
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            moods.forEach { mood ->
                Box(
                    Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.055f))
                        .border(1.dp, Color(0x1EFFFFFF), CircleShape).padding(horizontal = 15.dp, vertical = 8.dp)
                ) { Text(mood, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp) }
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 104.dp)) {
            Text("Quick Picks", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().height(235.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(demoTracks.take(6), key = { it.id }) { track ->
                    TrackCard(track, appState.activeTrack?.id == track.id) { appState.playTrack(track) }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Albums & Releases", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxWidth().height(250.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(demoAlbums) { album ->
                    AlbumCard(album)
                }
            }
        }
    }
}

@Composable
private fun TrackCard(track: Track, active: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(68.dp).clip(RoundedCornerShape(14.dp))
            .background(if (active) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.045f))
            .border(1.dp, if (active) Color(0x55FFFFFF) else Color(0x18FFFFFF), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(coverBrush(track.id)))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist, color = Color.White.copy(alpha = 0.54f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun AlbumCard(album: DemoAlbum) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(15.dp)).background(coverBrush(album.title)))
        Spacer(Modifier.height(6.dp))
        Text(album.title, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${album.artist} • ${album.year}", color = Color.White.copy(alpha = 0.52f), fontSize = 10.sp)
    }
}

private fun coverBrush(seed: String): Brush {
    val index = seed.hashCode().and(0x7fffffff)
    val colors = listOf(
        listOf(Color(0xFF9AA6B2), Color(0xFF343842)),
        listOf(Color(0xFFBCCB45), Color(0xFF30321F)),
        listOf(Color(0xFFBFC6C8), Color(0xFF64676A)),
        listOf(Color(0xFF87B8CF), Color(0xFF2D4651))
    )
    return Brush.linearGradient(colors[index % colors.size])
}

@Composable
private fun RightPanel(appState: AppState, onClose: () -> Unit, onOpenLyrics: () -> Unit) {
    Column(
        Modifier.width(275.dp).fillMaxHeight().clip(RoundedCornerShape(22.dp))
            .liquidGlass(RoundedCornerShape(22.dp), LiquidGlassSpec(tint = Color(0xD9101015)))
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Sedang Diputar", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Text("×", color = Color.White.copy(alpha = 0.75f), fontSize = 19.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(18.dp)).background(coverBrush(appState.activeTrack?.id ?: "")))
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(appState.activeTrack?.title ?: "Belum ada lagu", color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(appState.activeTrack?.artist ?: "", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
            }
            Icon(Icons.Default.FavoriteBorder, null, tint = Color.White)
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().clip(CircleShape).background(Color.White.copy(alpha = 0.07f)).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text("Mulai Radio Tanpa Batas", color = Color.White, fontSize = 11.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text("Cuplikan Lirik", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(Modifier.height(5.dp))
        Box(Modifier.fillMaxWidth().height(105.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.045f)).padding(10.dp)) {
            Text(appState.lyrics.getOrNull(appState.activeLyricIndex)?.text ?: "Lirik belum tersedia", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
        }
        Box(Modifier.fillMaxWidth().padding(top = 5.dp).clickable(onClick = onOpenLyrics), contentAlignment = Alignment.CenterEnd) {
            Text("Layar Penuh", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text("Next in Queue", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        appState.queue.take(4).forEachIndexed { index, track ->
            Row(
                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp))
                    .clickable { appState.playTrack(track) }.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(coverBrush(track.id)))
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(track.title, color = Color.White, fontSize = 11.sp, maxLines = 1)
                    Text(track.artist, color = Color.White.copy(alpha = 0.52f), fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun FloatingPlayer(appState: AppState, rightPanelOpen: Boolean, onToggleRight: () -> Unit, onOpenLyrics: () -> Unit) {
    var volume by remember { mutableStateOf(0.72f) }
    val position = if (appState.durationMs > 0) appState.positionMs.toFloat() / appState.durationMs.toFloat() else 0f
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Row(
            Modifier.width(780.dp).height(72.dp).padding(bottom = 6.dp).clip(RoundedCornerShape(22.dp))
                .liquidGlass(RoundedCornerShape(22.dp), LiquidGlassSpec(tint = Color(0xE517171D)))
                .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(22.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(coverBrush(appState.activeTrack?.id ?: "")))
            Spacer(Modifier.width(9.dp))
            Column(Modifier.width(160.dp)) {
                Text(appState.activeTrack?.title ?: "Belum ada lagu", color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(appState.activeTrack?.artist ?: "", color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.FavoriteBorder, null, tint = Color.White) }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { appState.setShuffle(!appState.shuffleEnabled) }) { Icon(Icons.Default.Shuffle, null, tint = if (appState.shuffleEnabled) Color.White else Color.White.copy(alpha = 0.65f)) }
            IconButton(onClick = { appState.previous() }) { Icon(Icons.Default.SkipPrevious, null, tint = Color.White) }
            IconButton(onClick = { appState.togglePlay() }, modifier = Modifier.size(42.dp).background(Color.White, CircleShape)) {
                Icon(if (appState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.Black)
            }
            IconButton(onClick = { appState.next() }) { Icon(Icons.Default.SkipNext, null, tint = Color.White) }
            IconButton(onClick = { appState.cycleRepeatMode() }) { Icon(Icons.Default.Repeat, null, tint = if (appState.repeatMode.name == "OFF") Color.White.copy(alpha = 0.65f) else Color.White) }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.width(150.dp)) {
                Slider(position, { appState.seek((it * appState.durationMs).toLong()) }, modifier = Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatTime(appState.positionMs), color = Color.White.copy(alpha = 0.55f), fontSize = 9.sp)
                    Text(formatTime(appState.durationMs), color = Color.White.copy(alpha = 0.55f), fontSize = 9.sp)
                }
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onOpenLyrics) { Icon(Icons.Default.Lyrics, null, tint = Color.White) }
            IconButton(onClick = onToggleRight) { Icon(Icons.Default.QueueMusic, null, tint = if (rightPanelOpen) Color.White else Color.White.copy(alpha = 0.6f)) }
            Icon(Icons.Default.VolumeUp, null, tint = Color.White, modifier = Modifier.size(18.dp))
            Slider(volume, { volume = it; appState.setVolume(it) }, modifier = Modifier.width(70.dp).height(18.dp))
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}
