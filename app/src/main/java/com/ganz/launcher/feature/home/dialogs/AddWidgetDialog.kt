package com.ganz.launcher.feature.home.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.design.widget.WidgetSize
import com.ganz.launcher.core.design.widget.WidgetType

@Composable
fun AddWidgetDialog(
    currentPageIndex: Int,
    onDismiss: () -> Unit,
    onAddWidget: (WidgetType, WidgetSize, Int) -> Unit
) {
    val colors = LocalCustomColors.current
    var selectedType by remember { mutableStateOf(WidgetType.CLOCK_DATE) }
    var selectedSize by remember { mutableStateOf(WidgetSize.MEDIUM) }
    var targetPage by remember { mutableStateOf(currentPageIndex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.secondaryBackground,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Text(text = "Tambah Widget Ke Home", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(text = "Pilih Jenis Widget:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentCyan)
                WidgetType.values().forEach { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selectedType == type) colors.primaryViolet.copy(alpha = 0.3f)
                                else colors.glassPanel.copy(alpha = 0.4f)
                            )
                            .clickable { selectedType = type }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = type.title,
                            color = if (selectedType == type) colors.primaryViolet else colors.textPrimary,
                            fontWeight = if (selectedType == type) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Ukuran Widget:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WidgetSize.values().forEach { size ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selectedSize == size) colors.electricBlue
                                    else colors.glassPanel
                                )
                                .clickable { selectedSize = size },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = size.label, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Halaman Target:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.accentCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "Kiri (0)", 1 to "Utama (1)", 2 to "Kanan (2)").forEach { (pIndex, pLabel) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (targetPage == pIndex) colors.primaryViolet
                                    else colors.glassPanel
                                )
                                .clickable { targetPage = pIndex },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = pLabel, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAddWidget(selectedType, selectedSize, targetPage) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryViolet)
            ) {
                Text(text = "Tambah", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal", color = colors.textSecondary)
            }
        }
    )
}
