package com.ganz.launcher.feature.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem

@Composable
fun HomeFolderTile(
    folderItem: HomeWorkspaceItem,
    appsByPackage: Map<String, AppInfo>,
    iconSize: Dp,
    isEditMode: Boolean,
    onOpenFolder: () -> Unit,
    onLaunchDirectApp: (String) -> Unit,
    onToggleFolderSize: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "folder_tile_scale"
    )

    val folderApps = remember(folderItem.folderPackages, appsByPackage) {
        folderItem.folderPackages.mapNotNull { appsByPackage[it] }
    }
    val isLargeFolder = folderItem.colSpan >= 2 && folderItem.rowSpan >= 2

    Box(
        modifier = modifier
            .fillMaxSize()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onOpenFolder
            )
    ) {
        if (isLargeFolder) {
            // Modern 2x2 Expanded Frosted Folder Card
            ModernBlurPanel(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 24.dp,
                tintAlpha = 0.50f,
                highlightBorder = isEditMode,
                accentColor = colors.accentCyan
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = folderItem.folderTitle.ifBlank { "Folder" },
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${folderApps.size}",
                            color = colors.accentCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val displayApps = folderApps.take(4)
                    if (displayApps.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = colors.textSecondary.copy(alpha = 0.6f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (rowIdx in 0 until 2) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (colIdx in 0 until 2) {
                                        val idx = rowIdx * 2 + colIdx
                                        val app = displayApps.getOrNull(idx)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (app != null) {
                                                AppIconBox(
                                                    iconBitmap = app.iconBitmap,
                                                    label = app.label,
                                                    modifier = Modifier
                                                        .sizeIn(maxWidth = 40.dp, maxHeight = 40.dp)
                                                        .aspectRatio(1f)
                                                        .clip(RoundedCornerShape(11.dp))
                                                        .clickable {
                                                            if (isEditMode) onOpenFolder()
                                                            else onLaunchDirectApp(app.packageName)
                                                        },
                                                    shape = RoundedCornerShape(11.dp),
                                                    backgroundColor = colors.glassPanel.copy(alpha = 0.55f),
                                                    contentPadding = 4.dp,
                                                    fallbackFontSize = 13.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Compact 1x1 Frosted Folder Tile with 2x2 Mini Icons
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ModernBlurPanel(
                    modifier = Modifier.size(iconSize),
                    cornerRadius = (iconSize * 0.30f).coerceIn(14.dp, 20.dp),
                    tintAlpha = 0.52f,
                    highlightBorder = isEditMode,
                    accentColor = colors.accentCyan
                ) {
                    val previewApps = folderApps.take(4)
                    if (previewApps.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = folderItem.folderTitle,
                                tint = colors.accentCyan,
                                modifier = Modifier.size(iconSize * 0.48f)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            for (r in 0 until 2) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    for (c in 0 until 2) {
                                        val app = previewApps.getOrNull(r * 2 + c)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (app != null) {
                                                AppIconBox(
                                                    iconBitmap = app.iconBitmap,
                                                    label = app.label,
                                                    modifier = Modifier.fillMaxSize(),
                                                    shape = RoundedCornerShape(5.dp),
                                                    backgroundColor = colors.secondaryBackground.copy(alpha = 0.5f),
                                                    contentPadding = 1.dp,
                                                    fallbackFontSize = 8.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = folderItem.folderTitle.ifBlank { "Folder" },
                    color = colors.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (isEditMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(colors.electricBlue)
                        .clickable(onClick = onToggleFolderSize),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AspectRatio,
                        contentDescription = "Ubah ukuran folder",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus folder",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
