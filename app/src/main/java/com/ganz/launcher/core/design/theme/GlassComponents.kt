package com.ganz.launcher.core.design.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun FuturisticBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalCustomColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.mainBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Deep background subtle radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.primaryViolet.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = Offset(width * 0.7f, height * 0.25f),
                    radius = width * 0.9f
                ),
                radius = width * 0.9f,
                center = Offset(width * 0.7f, height * 0.25f)
            )

            // Curved glowing futuristic light wave 1
            val path1 = Path().apply {
                moveTo(width * 0.1f, 0f)
                cubicTo(
                    width * 0.9f, height * 0.2f,
                    width * 0.2f, height * 0.65f,
                    width * 0.8f, height
                )
            }
            drawPath(
                path = path1,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.electricBlue.copy(alpha = 0.45f),
                        colors.primaryViolet.copy(alpha = 0.55f),
                        colors.accentCyan.copy(alpha = 0.25f)
                    )
                ),
                style = Stroke(width = 120f)
            )

            // Curved light wave 2 (accent thin line)
            val path2 = Path().apply {
                moveTo(width * 0.4f, 0f)
                cubicTo(
                    width * 1.1f, height * 0.35f,
                    width * 0.05f, height * 0.75f,
                    width * 1.0f, height * 0.95f
                )
            }
            drawPath(
                path = path2,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.accentCyan.copy(alpha = 0.60f),
                        colors.primaryViolet.copy(alpha = 0.70f)
                    )
                ),
                style = Stroke(width = 18f)
            )
        }

        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    backgroundColor: Color = LocalCustomColors.current.glassPanel,
    borderColor: Color = LocalCustomColors.current.glassBorder,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = LocalCustomColors.current.primaryViolet.copy(alpha = 0.3f),
                spotColor = LocalCustomColors.current.electricBlue.copy(alpha = 0.4f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        backgroundColor.copy(alpha = 0.85f),
                        backgroundColor.copy(alpha = 0.65f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        borderColor,
                        borderColor.copy(alpha = 0.05f),
                        borderColor.copy(alpha = 0.3f)
                    )
                ),
                shape = shape
            )
    ) {
        content()
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "glass_button_scale"
    )

    GlassCard(
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        cornerRadius = cornerRadius,
        content = content
    )
}
