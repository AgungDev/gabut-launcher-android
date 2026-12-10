package com.ganz.launcher.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ganz.launcher.core.design.theme.GlassCard
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.PackageManagerHelper

@Composable
fun HomeDockBar(
    onOpenAppDrawer: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalCustomColors.current

    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            cornerRadius = 34.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Telephone
                DockIconButton(
                    vectorIcon = Icons.Default.Phone,
                    tint = Color(0xFF4CAF50),
                    onClick = { PackageManagerHelper.launchDefaultDialer(context) }
                )

                // 2. Contacts
                DockIconButton(
                    vectorIcon = Icons.Default.Contacts,
                    tint = Color(0xFF00BCD4),
                    onClick = { PackageManagerHelper.launchDefaultContacts(context) }
                )

                // 3. All Apps
                DockIconButton(
                    vectorIcon = Icons.Default.GridView,
                    tint = colors.primaryViolet,
                    isPrimary = true,
                    onClick = onOpenAppDrawer
                )

                // 4. Photos
                DockIconButton(
                    vectorIcon = Icons.Default.PhotoLibrary,
                    tint = Color(0xFFFF9800),
                    onClick = { PackageManagerHelper.launchDefaultGallery(context) }
                )

                // 5. Music
                DockIconButton(
                    vectorIcon = Icons.Default.MusicNote,
                    tint = Color(0xFFE91E63),
                    onClick = { PackageManagerHelper.launchDefaultMusic(context) }
                )
            }
        }
    }
}

@Composable
fun DockIconButton(
    vectorIcon: ImageVector,
    tint: Color,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Box(
        modifier = Modifier
            .size(if (isPrimary) 52.dp else 44.dp)
            .clip(CircleShape)
            .background(
                if (isPrimary) colors.primaryViolet.copy(alpha = 0.35f)
                else colors.glassPanel.copy(alpha = 0.55f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = vectorIcon,
            contentDescription = "Dock Item",
            tint = tint,
            modifier = Modifier.size(if (isPrimary) 28.dp else 22.dp)
        )
    }
}
