package ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import core.state.AppState
import ui.components.LiquidButton
import ui.components.LiquidSlider
import ui.theme.liquidGlass

@Composable
fun LyricsScreen(appState: AppState) {
    Row(Modifier.fillMaxSize().padding(28.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        Column(Modifier.weight(0.86f), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(360.dp).clip(RoundedCornerShape(28.dp))
                    .liquidGlass(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            )
            Spacer(Modifier.height(18.dp))
            Text(appState.activeTrack?.title ?: "Belum ada lagu", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text(appState.activeTrack?.artist ?: "NOCTY", color = Color.White.copy(alpha = 0.58f), fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            LiquidSlider(
                if (appState.durationMs > 0) (appState.positionMs.toFloat() / appState.durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
                { appState.seek((it * appState.durationMs).toLong()) },
                Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidButton("Prev", Modifier.weight(1f)) { appState.previous() }
                LiquidButton(if (appState.isPlaying) "Pause" else "Play", Modifier.weight(1.25f)) { appState.togglePlay() }
                LiquidButton("Next", Modifier.weight(1f)) { appState.next() }
            }
        }

        Column(
            Modifier.weight(1.14f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp)
        ) {
            if (appState.lyrics.isEmpty()) {
                Text("Lirik sinkron belum tersedia.", color = Color.White.copy(alpha = 0.55f), fontSize = 18.sp)
            } else {
                appState.lyrics.forEachIndexed { index, line ->
                    val distance = if (appState.activeLyricIndex >= 0) kotlin.math.abs(index - appState.activeLyricIndex) else 99
                    val alpha = when (distance) {
                        0 -> 1f
                        1 -> 0.62f
                        2 -> 0.36f
                        else -> 0.16f
                    }
                    val scale by animateFloatAsState(
                        if (distance == 0) 1f else (1f - distance.coerceAtMost(3) * 0.04f).coerceAtLeast(0.88f),
                        animationSpec = spring(dampingRatio = 0.78f),
                        label = "lyric-depth"
                    )
                    Text(
                        line.text,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp).graphicsLayer { this.alpha = alpha; scaleX = scale; scaleY = scale; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) },
                        color = Color.White,
                        fontSize = if (distance == 0) 28.sp else 24.sp,
                        fontWeight = if (distance == 0) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}
