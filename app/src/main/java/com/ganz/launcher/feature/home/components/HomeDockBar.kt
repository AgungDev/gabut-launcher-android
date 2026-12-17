package com.ganz.launcher.feature.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.theme.ModernBlurPanel
import com.ganz.launcher.core.platform.PackageManagerHelper

@Composable
fun HomeDockBar(
    onOpenAppDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalCustomColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        ModernBlurPanel(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .height(68.dp),
            cornerRadius = 34.dp,
            tintAlpha = 0.54f
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockIconButton(
                    vectorIcon = Icons.Default.Phone,
                    tint = Color(0xFF4CAF50),
                    onClick = { PackageManagerHelper.launchDefaultDialer(context) }
                )

                DockIconButton(
                    vectorIcon = Icons.Default.Contacts,
                    tint = colors.accentCyan,
                    onClick = { PackageManagerHelper.launchDefaultContacts(context) }
                )

                DockIconButton(
                    vectorIcon = Icons.Default.GridView,
                    tint = colors.primaryViolet,
                    isPrimary = true,
                    onClick = onOpenAppDrawer
                )

                DockIconButton(
                    vectorIcon = Icons.Default.PhotoLibrary,
                    tint = Color(0xFFFF9800),
                    onClick = { PackageManagerHelper.launchDefaultGallery(context) }
                )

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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "dock_btn_scale"
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .size(if (isPrimary) 52.dp else 44.dp)
            .clip(CircleShape)
            .background(
                if (isPrimary) colors.primaryViolet.copy(alpha = 0.32f)
                else colors.glassPanel.copy(alpha = 0.50f)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = vectorIcon,
            contentDescription = "Dock Item",
            tint = tint,
            modifier = Modifier.size(if (isPrimary) 27.dp else 22.dp)
        )
    }
}
