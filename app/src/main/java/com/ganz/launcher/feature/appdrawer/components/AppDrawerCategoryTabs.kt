package com.ganz.launcher.feature.appdrawer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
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
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.feature.appdrawer.AppCategory

@Composable
fun AppDrawerCategoryTabs(
    selectedCategory: AppCategory,
    onCategorySelected: (AppCategory) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CategoryPill(
            label = "Semua",
            icon = Icons.Default.GridView,
            isSelected = selectedCategory == AppCategory.SEMUA,
            onClick = { onCategorySelected(AppCategory.SEMUA) }
        )
        CategoryPill(
            label = "Favorit",
            icon = Icons.Default.Star,
            isSelected = selectedCategory == AppCategory.FAVORIT,
            onClick = { onCategorySelected(AppCategory.FAVORIT) }
        )
        CategoryPill(
            label = "Sistem",
            icon = Icons.Default.Settings,
            isSelected = selectedCategory == AppCategory.SISTEM,
            onClick = { onCategorySelected(AppCategory.SISTEM) }
        )
        CategoryPill(
            label = "Media",
            icon = Icons.Default.PlayArrow,
            isSelected = selectedCategory == AppCategory.MEDIA,
            onClick = { onCategorySelected(AppCategory.MEDIA) }
        )
    }
}

@Composable
fun CategoryPill(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isSelected) colors.primaryViolet
                else colors.glassPanel.copy(alpha = 0.6f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else colors.textSecondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isSelected) Color.White else colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
