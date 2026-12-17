package com.ganz.launcher.feature.home.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.AppInfo
import com.ganz.launcher.core.platform.PackageManagerHelper
import com.ganz.launcher.feature.home.model.HomeItemType
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem

@Composable
fun HomeItemActionDialog(
    item: HomeWorkspaceItem,
    appInfo: AppInfo?,
    existingFolders: List<HomeWorkspaceItem>,
    pageCount: Int,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onResize: () -> Unit,
    onMoveToFolder: (targetFolderId: String) -> Unit,
    onCreateFolderWithApp: () -> Unit,
    onAddAppsToFolder: () -> Unit,
    onMoveToPage: (Int) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalCustomColors.current
    var showFolderPicker by remember { mutableStateOf(false) }

    val headerTitle = when (item.type) {
        HomeItemType.APP -> appInfo?.label ?: item.packageName.substringAfterLast('.')
        HomeItemType.FOLDER -> item.folderTitle.ifBlank { "Folder" }
        HomeItemType.APP_WIDGET -> item.widgetLabel.ifBlank { "Widget Aplikasi" }
        HomeItemType.CLOCK_WIDGET -> item.widgetLabel.ifBlank { "Jam & Tanggal" }
        HomeItemType.FAVORITES_WIDGET -> item.widgetLabel.ifBlank { "Aplikasi Favorit" }
        HomeItemType.RECENTS_WIDGET -> item.widgetLabel.ifBlank { "Aplikasi Terbaru" }
        HomeItemType.LOCK_SCREEN_WIDGET -> item.widgetLabel.ifBlank { "Kunci Layar" }
        HomeItemType.PERFORMANCE_WIDGET -> item.widgetLabel.ifBlank { "Cek Performa" }
    }

    Dialog(onDismissRequest = onDismiss) {
        ModernBlurPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            cornerRadius = 26.dp,
            tintAlpha = 0.78f,
            highlightBorder = true,
            accentColor = colors.primaryViolet
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = headerTitle,
                    color = colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (showFolderPicker && item.type == HomeItemType.APP) {
                    Text(
                        text = "Pilih folder tujuan:",
                        color = colors.accentCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    existingFolders.forEach { folder ->
                        ActionRowItem(
                            icon = Icons.Default.Folder,
                            label = "${folder.folderTitle.ifBlank { "Folder" }} (${folder.folderPackages.size})",
                            tint = colors.accentCyan,
                            onClick = {
                                onMoveToFolder(folder.id)
                                onDismiss()
                            }
                        )
                    }

                    ActionRowItem(
                        icon = Icons.Default.CreateNewFolder,
                        label = "Buat Folder Baru",
                        tint = colors.primaryViolet,
                        onClick = {
                            onDismiss()
                            onCreateFolderWithApp()
                        }
                    )
                } else {
                    when (item.type) {
                        HomeItemType.APP -> {
                            ActionRowItem(
                                icon = Icons.Default.PlayArrow,
                                label = "Buka Aplikasi",
                                tint = colors.electricBlue,
                                onClick = {
                                    onDismiss()
                                    onOpen()
                                }
                            )
                            ActionRowItem(
                                icon = Icons.Default.CreateNewFolder,
                                label = "Masukkan ke Folder",
                                tint = colors.accentCyan,
                                onClick = {
                                    if (existingFolders.isEmpty()) {
                                        onDismiss()
                                        onCreateFolderWithApp()
                                    } else {
                                        showFolderPicker = true
                                    }
                                }
                            )
                            ActionRowItem(
                                icon = Icons.Default.Info,
                                label = "Detail Aplikasi",
                                tint = colors.primaryViolet,
                                onClick = {
                                    onDismiss()
                                    PackageManagerHelper.openAppDetails(context, item.packageName)
                                }
                            )
                        }

                        HomeItemType.FOLDER -> {
                            ActionRowItem(
                                icon = Icons.Default.Folder,
                                label = "Buka Folder",
                                tint = colors.accentCyan,
                                onClick = {
                                    onDismiss()
                                    onOpen()
                                }
                            )
                            ActionRowItem(
                                icon = Icons.Default.Add,
                                label = "Tambah Aplikasi ke Folder",
                                tint = colors.primaryViolet,
                                onClick = {
                                    onDismiss()
                                    onAddAppsToFolder()
                                }
                            )
                            ActionRowItem(
                                icon = Icons.Default.AspectRatio,
                                label = if (item.colSpan >= 2) "Ubah ke Ukuran 1×1" else "Perbesar ke Ukuran 2×2",
                                tint = colors.electricBlue,
                                onClick = {
                                    onDismiss()
                                    onResize()
                                }
                            )
                        }

                        HomeItemType.APP_WIDGET,
                        HomeItemType.CLOCK_WIDGET,
                        HomeItemType.FAVORITES_WIDGET,
                        HomeItemType.LOCK_SCREEN_WIDGET,
                        HomeItemType.PERFORMANCE_WIDGET -> {
                            ActionRowItem(
                                icon = Icons.Default.AspectRatio,
                                label = "Atur Ukuran (${item.colSpan}×${item.rowSpan})",
                                tint = colors.accentCyan,
                                onClick = {
                                    onDismiss()
                                    onResize()
                                }
                            )
                        }

                        HomeItemType.RECENTS_WIDGET -> {
                            // Ukuran 4x1 fixed tidak dapat diubah; hanya bisa pindah posisi/halaman atau dihapus
                        }
                    }

                    // Page mover row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.secondaryBackground.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Halaman",
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val totalTargets = (pageCount + 1).coerceIn(2, 5)
                            repeat(totalTargets) { idx ->
                                val isCurrent = item.pageIndex == idx
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isCurrent) colors.primaryViolet
                                            else colors.glassPanel.copy(alpha = 0.6f)
                                        )
                                        .clickable {
                                            onMoveToPage(idx)
                                            onDismiss()
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    ActionRowItem(
                        icon = Icons.Default.Delete,
                        label = when (item.type) {
                            HomeItemType.APP -> "Hapus dari Home"
                            HomeItemType.FOLDER -> "Hapus Folder"
                            HomeItemType.APP_WIDGET,
                            HomeItemType.CLOCK_WIDGET,
                            HomeItemType.FAVORITES_WIDGET,
                            HomeItemType.RECENTS_WIDGET,
                            HomeItemType.LOCK_SCREEN_WIDGET,
                            HomeItemType.PERFORMANCE_WIDGET -> "Hapus Widget"
                        },
                        tint = Color(0xFFFF5252),
                        isDestructive = true,
                        onClick = {
                            onDismiss()
                            onDelete()
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tutup",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionRowItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isDestructive) Color(0xFFFF5252).copy(alpha = 0.16f)
                else colors.glassPanel.copy(alpha = 0.55f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            color = if (isDestructive) Color(0xFFFF6B6B) else colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = if (isDestructive) FontWeight.Bold else FontWeight.Medium
        )
    }
}
