package com.ganz.launcher.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.GlassActionPill
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.feature.home.model.HomeWorkspaceItem

@Composable
fun HomeEditActionBar(
    onAddApps: () -> Unit,
    onAddFolder: () -> Unit,
    onAddWidget: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current

    ModernBlurPanel(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        cornerRadius = 24.dp,
        tintAlpha = 0.62f,
        highlightBorder = true,
        accentColor = colors.primaryViolet
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditActionItem(
                icon = Icons.Default.Apps,
                label = "Aplikasi",
                tint = colors.accentCyan,
                onClick = onAddApps
            )
            EditActionItem(
                icon = Icons.Default.CreateNewFolder,
                label = "Folder",
                tint = colors.electricBlue,
                onClick = onAddFolder
            )
            EditActionItem(
                icon = Icons.Default.Widgets,
                label = "Widget",
                tint = colors.primaryViolet,
                onClick = onAddWidget
            )
            EditActionItem(
                icon = Icons.Default.Palette,
                label = "Tema",
                tint = Color(0xFFFFB74D),
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun EditActionItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = colors.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun HomeWidgetResizeHud(
    item: HomeWorkspaceItem,
    maxColumns: Int,
    pageCount: Int,
    onResize: (Int, Int) -> Unit,
    onMoveOrder: (Int) -> Unit,
    onMoveToPage: (Int) -> Unit,
    onDelete: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    val presets = listOf(
        2 to 1,
        2 to 2,
        maxColumns to 1,
        maxColumns to 2,
        maxColumns to 3,
        maxColumns to 4
    ).distinct().filter { it.first <= maxColumns }

    ModernBlurPanel(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        cornerRadius = 26.dp,
        tintAlpha = 0.72f,
        highlightBorder = true,
        accentColor = colors.accentCyan
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.widgetLabel.ifBlank { "Atur Ukuran Widget" },
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "Ukuran saat ini: ${item.colSpan} kolom × ${item.rowSpan} baris",
                        color = colors.accentCyan,
                        fontSize = 11.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935).copy(alpha = 0.25f))
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    GlassActionPill(
                        onClick = onDone,
                        cornerRadius = 14.dp,
                        accentColor = colors.primaryViolet
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selesai",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("OK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Width & Height steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DimensionStepper(
                    label = "Lebar",
                    value = item.colSpan,
                    min = 1,
                    max = maxColumns,
                    onChange = { newCol -> onResize(newCol, item.rowSpan) },
                    modifier = Modifier.weight(1f)
                )
                DimensionStepper(
                    label = "Tinggi",
                    value = item.rowSpan,
                    min = 1,
                    max = 4,
                    onChange = { newRow -> onResize(item.colSpan, newRow) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick size presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { (c, r) ->
                    val active = item.colSpan == c && item.rowSpan == r
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (active) colors.primaryViolet
                                else colors.glassPanel.copy(alpha = 0.6f)
                            )
                            .clickable { onResize(c, r) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${c}×${r}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Order & Page controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Urutan:", color = colors.textSecondary, fontSize = 11.sp)
                    SmallIconChip(icon = Icons.AutoMirrored.Filled.ArrowBack, onClick = { onMoveOrder(-1) })
                    SmallIconChip(icon = Icons.AutoMirrored.Filled.ArrowForward, onClick = { onMoveOrder(1) })
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Halaman:", color = colors.textSecondary, fontSize = 11.sp)
                    repeat(pageCount.coerceAtMost(5)) { idx ->
                        val isCurrent = item.pageIndex == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCurrent) colors.electricBlue
                                    else colors.glassPanel.copy(alpha = 0.55f)
                                )
                                .clickable { onMoveToPage(idx) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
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
        }
    }
}

@Composable
private fun DimensionStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCustomColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.secondaryBackground.copy(alpha = 0.65f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (value > min) colors.glassPanel
                        else colors.glassPanel.copy(alpha = 0.3f)
                    )
                    .clickable(enabled = value > min) { onChange(value - 1) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Kurangi $label",
                    tint = if (value > min) Color.White else colors.textSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
            }

            Text(
                text = "$value",
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (value < max) colors.electricBlue
                        else colors.glassPanel.copy(alpha = 0.3f)
                    )
                    .clickable(enabled = value < max) { onChange(value + 1) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah $label",
                    tint = if (value < max) Color.White else colors.textSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun SmallIconChip(
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(colors.glassPanel.copy(alpha = 0.7f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(14.dp)
        )
    }
}
