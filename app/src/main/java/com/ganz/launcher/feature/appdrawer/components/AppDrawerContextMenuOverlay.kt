package com.ganz.launcher.feature.appdrawer.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.AppInfo
import kotlin.math.roundToInt

@Immutable
data class AppDrawerMenuAnchor(
    val app: AppInfo,
    val itemBoundsInWindow: Rect,
    val iconBoundsInWindow: Rect
)

@Composable
fun AppDrawerContextMenuOverlay(
    anchor: AppDrawerMenuAnchor,
    drawerRootOffsetInWindow: Offset,
    drawerContainerSize: IntSize,
    topPadding: Dp,
    bottomPadding: Dp,
    isFavorite: Boolean,
    isPinnedFavorite: Boolean = false,
    canUninstall: Boolean = true,
    onDismiss: () -> Unit,
    onLaunchApp: () -> Unit,
    onAddToHome: (() -> Unit)?,
    onToggleFavorite: () -> Unit,
    onOpenDetails: () -> Unit,
    onUninstall: () -> Unit
) {
    val colors = LocalCustomColors.current
    val density = LocalDensity.current

    var appear by remember(anchor.app.packageName) { mutableStateOf(false) }
    LaunchedEffect(anchor.app.packageName) {
        appear = true
    }

    val menuWidthDp = 232.dp
    val edgeMarginPx = with(density) { 14.dp.toPx() }
    val anchorGapPx = with(density) { 10.dp.toPx() }
    val topSafePx = with(density) { (topPadding + 12.dp).toPx() }
    val bottomSafePx = with(density) { (bottomPadding + 16.dp).toPx() }

    val containerW = drawerContainerSize.width.coerceAtLeast(1).toFloat()
    val containerH = drawerContainerSize.height.coerceAtLeast(1).toFloat()

    // Convert window coordinates to local overlay coordinates
    val localItemRect = remember(anchor.itemBoundsInWindow, drawerRootOffsetInWindow) {
        anchor.itemBoundsInWindow.translate(-drawerRootOffsetInWindow.x, -drawerRootOffsetInWindow.y)
    }
    val localIconRect = remember(anchor.iconBoundsInWindow, drawerRootOffsetInWindow) {
        anchor.iconBoundsInWindow.translate(-drawerRootOffsetInWindow.x, -drawerRootOffsetInWindow.y)
    }

    val defaultMenuWidthPx = with(density) { menuWidthDp.toPx() }.coerceAtMost(containerW - edgeMarginPx * 2f)
    val baseHeightDp = (if (onAddToHome != null) 288.dp else 242.dp) - (if (canUninstall) 0.dp else 54.dp)
    val defaultMenuHeightPx = with(density) { baseHeightDp.toPx() }
    var measuredMenuSize by remember(anchor.app.packageName) {
        mutableStateOf(IntSize(defaultMenuWidthPx.roundToInt(), defaultMenuHeightPx.roundToInt()))
    }

    val menuW = measuredMenuSize.width.toFloat().coerceAtLeast(1f)
    val menuH = measuredMenuSize.height.toFloat().coerceAtLeast(1f)

    // Smart placement: prefer below the selected app, then beside (right/left), then above
    val spaceBelow = (containerH - bottomSafePx) - (localItemRect.bottom + anchorGapPx)
    val spaceAbove = (localItemRect.top - anchorGapPx) - topSafePx
    val spaceRight = (containerW - edgeMarginPx) - (localItemRect.right + anchorGapPx)
    val spaceLeft = (localItemRect.left - anchorGapPx) - edgeMarginPx

    val placement = remember(
        localItemRect,
        containerW,
        containerH,
        menuW,
        menuH,
        topSafePx,
        bottomSafePx
    ) {
        val isLeftHalf = localItemRect.center.x < containerW * 0.5f

        when {
            // 1. Directly below the selected app
            spaceBelow >= menuH -> {
                val rawX = if (isLeftHalf) localItemRect.left else localItemRect.right - menuW
                val x = rawX.coerceIn(edgeMarginPx, (containerW - edgeMarginPx - menuW).coerceAtLeast(edgeMarginPx))
                val y = localItemRect.bottom + anchorGapPx
                Triple(
                    IntOffset(x.roundToInt(), y.roundToInt()),
                    TransformOrigin(if (isLeftHalf) 0.12f else 0.88f, 0f),
                    true
                )
            }
            // 2. Beside the selected app (right side) when vertical space below is tight
            spaceRight >= menuW -> {
                val x = localItemRect.right + anchorGapPx
                val rawY = localItemRect.top
                val y = rawY.coerceIn(topSafePx, (containerH - bottomSafePx - menuH).coerceAtLeast(topSafePx))
                Triple(
                    IntOffset(x.roundToInt(), y.roundToInt()),
                    TransformOrigin(0f, 0.25f),
                    false
                )
            }
            // 3. Beside the selected app (left side)
            spaceLeft >= menuW -> {
                val x = localItemRect.left - anchorGapPx - menuW
                val rawY = localItemRect.top
                val y = rawY.coerceIn(topSafePx, (containerH - bottomSafePx - menuH).coerceAtLeast(topSafePx))
                Triple(
                    IntOffset(x.roundToInt(), y.roundToInt()),
                    TransformOrigin(1f, 0.25f),
                    false
                )
            }
            // 4. Directly above the selected app
            spaceAbove >= menuH -> {
                val rawX = if (isLeftHalf) localItemRect.left else localItemRect.right - menuW
                val x = rawX.coerceIn(edgeMarginPx, (containerW - edgeMarginPx - menuW).coerceAtLeast(edgeMarginPx))
                val y = localItemRect.top - anchorGapPx - menuH
                Triple(
                    IntOffset(x.roundToInt(), y.roundToInt()),
                    TransformOrigin(if (isLeftHalf) 0.12f else 0.88f, 1f),
                    false
                )
            }
            // 5. Fallback clamped next to icon without centering blindly
            else -> {
                val rawX = if (isLeftHalf) localItemRect.left else localItemRect.right - menuW
                val x = rawX.coerceIn(edgeMarginPx, (containerW - edgeMarginPx - menuW).coerceAtLeast(edgeMarginPx))
                val y = (containerH - bottomSafePx - menuH).coerceAtLeast(topSafePx)
                Triple(
                    IntOffset(x.roundToInt(), y.roundToInt()),
                    TransformOrigin(if (isLeftHalf) 0.15f else 0.85f, 0.85f),
                    false
                )
            }
        }
    }

    val (menuOffset, pivotOrigin, _) = placement

    val popScale by animateFloatAsState(
        targetValue = if (appear) 1f else 0.84f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "context_menu_scale"
    )
    val popAlpha by animateFloatAsState(
        targetValue = if (appear) 1f else 0f,
        animationSpec = tween(durationMillis = 170),
        label = "context_menu_alpha"
    )
    val iconLiftScale by animateFloatAsState(
        targetValue = if (appear) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 480f),
        label = "icon_lift_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f * popAlpha))
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ -> change.consume() }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        // Spotlight crisp unblurred selected app icon at its exact grid coordinates
        val iconSizeW = with(density) { localIconRect.width.toDp().coerceAtLeast(56.dp) }
        val iconSizeH = with(density) { localIconRect.height.toDp().coerceAtLeast(56.dp) }
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        localIconRect.left.roundToInt(),
                        localIconRect.top.roundToInt()
                    )
                }
                .size(width = iconSizeW, height = iconSizeH)
                .scale(iconLiftScale)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            ModernBlurPanel(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 18.dp,
                tintAlpha = 0.48f,
                highlightBorder = true,
                accentColor = colors.accentCyan
            ) {
                AppIconBox(
                    iconBitmap = anchor.app.iconBitmap,
                    label = anchor.app.label,
                    colors = colors,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = Color.Transparent,
                    contentPadding = 7.dp,
                    fallbackFontSize = 20.sp
                )
            }
            if (isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(colors.primaryViolet)
                )
            }
        }

        // Anchored Modern Frosted Glass Context Menu
        Box(
            modifier = Modifier
                .offset { menuOffset }
                .width(menuWidthDp)
                .onSizeChanged { measuredMenuSize = it }
                .graphicsLayer {
                    scaleX = popScale
                    scaleY = popScale
                    alpha = popAlpha
                    transformOrigin = pivotOrigin
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            ModernBlurPanel(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                tintAlpha = 0.72f,
                highlightBorder = true,
                accentColor = colors.primaryViolet
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    // Compact sleek header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = anchor.app.label,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isFavorite) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = colors.accentCyan,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        thickness = 0.7.dp,
                        color = Color.White.copy(alpha = 0.14f)
                    )

                    ContextMenuActionRow(
                        icon = Icons.Default.PlayArrow,
                        label = "Buka Aplikasi",
                        tint = colors.electricBlue,
                        onClick = onLaunchApp
                    )

                    if (onAddToHome != null) {
                        ContextMenuActionRow(
                            icon = Icons.AutoMirrored.Filled.AddToHomeScreen,
                            label = "Tambah ke Home",
                            tint = colors.accentCyan,
                            onClick = onAddToHome
                        )
                    }

                    ContextMenuActionRow(
                        icon = when {
                            isPinnedFavorite -> Icons.Default.Lock
                            isFavorite -> Icons.Default.StarBorder
                            else -> Icons.Default.Star
                        },
                        label = when {
                            isPinnedFavorite -> "Favorit Tetap"
                            isFavorite -> "Hapus Favorit"
                            else -> "Tambah Favorit"
                        },
                        tint = if (isPinnedFavorite) colors.accentCyan else colors.primaryViolet,
                        onClick = onToggleFavorite
                    )

                    ContextMenuActionRow(
                        icon = Icons.Default.Info,
                        label = "Info Aplikasi",
                        tint = colors.textPrimary.copy(alpha = 0.9f),
                        onClick = onOpenDetails
                    )

                    if (canUninstall) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            thickness = 0.7.dp,
                            color = Color.White.copy(alpha = 0.12f)
                        )

                        ContextMenuActionRow(
                            icon = Icons.Default.Delete,
                            label = "Copot Pemasangan",
                            tint = Color(0xFFFF6B6B),
                            isDestructive = true,
                            onClick = onUninstall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextMenuActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    isPressed && isDestructive -> Color(0xFFFF5252).copy(alpha = 0.24f)
                    isPressed -> Color.White.copy(alpha = 0.12f)
                    else -> Color.Transparent
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(tint.copy(alpha = if (isDestructive) 0.18f else 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Text(
            text = label,
            color = if (isDestructive) Color(0xFFFF7575) else colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = if (isDestructive) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
