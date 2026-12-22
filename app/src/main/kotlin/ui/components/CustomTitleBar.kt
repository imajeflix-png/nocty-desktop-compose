package ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState

@Composable
fun CustomTitleBar(
    state: WindowState,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(22.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Text("N", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
            Text("NOCTY", color = Color(0xFFE4E4E7))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            TitleBarIconButton(onClick = { state.isMinimized = true }) {
                Icon(Icons.Default.Minimize, "Minimize", tint = Color(0xFFE4E4E7), modifier = Modifier.size(16.dp))
            }
            TitleBarIconButton(onClick = {
                state.placement = if (state.placement == WindowPlacement.Maximized) WindowPlacement.Floating else WindowPlacement.Maximized
            }) {
                Icon(Icons.Default.CropSquare, "Maximize", tint = Color(0xFFE4E4E7), modifier = Modifier.size(16.dp))
            }
            TitleBarIconButton(close = true, onClick = onClose) {
                Icon(Icons.Default.Close, "Close", tint = Color(0xFFE4E4E7), modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun TitleBarIconButton(close: Boolean = false, onClick: () -> Unit, content: @Composable () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val background = when {
        hovered && close -> Color(0xFFE81123)
        hovered -> Color.White.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    Box(
        Modifier.size(30.dp).background(background, RoundedCornerShape(7.dp))
            .hoverable(interaction).clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}
