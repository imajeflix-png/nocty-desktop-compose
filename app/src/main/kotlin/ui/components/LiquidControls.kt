package ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import ui.theme.LiquidGlassSpec
import ui.theme.liquidGlass

private val liquidSpring = spring<Float>(dampingRatio = 0.76f, stiffness = Spring.StiffnessMedium)

@Composable
fun LiquidButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        when {
            pressed -> 0.96f
            hovered -> 1.035f
            else -> 1f
        },
        animationSpec = liquidSpring,
        label = "liquid-button-scale"
    )

    Box(
        modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .liquidGlass(RoundedCornerShape(20.dp), LiquidGlassSpec(tint = Color(0xAA101219), refraction = 1.35f))
            .hoverable(interaction)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .drawBehind {
                drawRect(
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)
                    )
                )
            }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (enabled) Color.White else Color.White.copy(alpha = 0.45f))
    }
}

@Composable
fun LiquidToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateDpAsState(
        if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid-toggle-thumb"
    )

    Box(
        modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(CircleShape)
            .liquidGlass(CircleShape, LiquidGlassSpec(tint = if (checked) Color(0xAA3A78D8) else Color(0xAA161922)))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = thumbOffset)
                .size(26.dp)
                .border(1.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                .background(Color.White.copy(alpha = 0.18f), CircleShape)
        )
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun LiquidSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f
) {
    var dragging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
    val thumbSize by animateDpAsState(
        if (dragging) 19.dp else 14.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "liquid-slider-thumb"
    )
    val thumbTravel = (widthPx - thumbSize.value).coerceAtLeast(0f)

    Box(
        modifier
            .height(32.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange) {
                detectDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false }
                ) { change, _ ->
                    change.consume()
                    val next = (change.position.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + next * (valueRange.endInclusive - valueRange.start))
                }
            }
    ) {
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .liquidGlass(CircleShape, LiquidGlassSpec(tint = Color(0x66161922), refraction = 1.1f))
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = (thumbTravel * fraction).dp)
                .size(thumbSize)
                .border(1.dp, Color.White.copy(alpha = 0.48f), CircleShape)
                .background(Color.White.copy(alpha = 0.22f), CircleShape)
        )
    }
}

@Composable
fun LiquidTabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val tabWidth = widthPx / tabs.size.coerceAtLeast(1)
    val indicatorOffset by animateDpAsState(
        (tabWidth * selectedIndex).dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "liquid-tab-indicator"
    )

    Box(
        modifier
            .height(38.dp)
            .liquidGlass(RoundedCornerShape(19.dp), LiquidGlassSpec(tint = Color(0x9910141A), refraction = 1.25f))
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f)}
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = indicatorOffset)
                .width((tabWidth / 1.15f).dp)
                .fillMaxHeight()
                .padding(vertical = 3.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(16.dp))
        )
        Row(Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, tab ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectedChange(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(tab, color = if (index == selectedIndex) Color.White else Color.White.copy(alpha = 0.58f))
                }
            }
        }
    }
}
