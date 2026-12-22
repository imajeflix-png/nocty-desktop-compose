package ui.island

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.geometry.Size
import ui.theme.liquidGlass

enum class IslandShapeMode { Island, Notch }

@Composable
fun DynamicIsland(shapeMode: IslandShapeMode, expanded: Boolean, content: @Composable () -> Unit) {
    val width by animateDpAsState(
        if (expanded) 520.dp else 272.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.72f)
    )
    val height by animateDpAsState(
        if (expanded) 190.dp else 42.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.72f)
    )
    val scale by animateFloatAsState(if (expanded) 1f else 0.96f)
    val shape: Shape = if (shapeMode == IslandShapeMode.Notch) {
        object : Shape {
            override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.34f, 0f)
                    cubicTo(size.width * 0.38f, 0f, size.width * 0.40f, 18f, size.width * 0.44f, 18f)
                    lineTo(size.width * 0.56f, 18f)
                    cubicTo(size.width * 0.60f, 18f, size.width * 0.62f, 0f, size.width * 0.66f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                return Outline.Generic(path)
            }
        }
    } else if (expanded) RoundedCornerShape(28.dp) else RoundedCornerShape(percent = 50)

    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(
            Modifier
                .width(width)
                .height(height)
                .liquidGlass(shape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
