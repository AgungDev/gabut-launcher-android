package com.ganz.launcher.feature.home.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.AppIconBox
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppInfo

@Composable
fun AppGridItemCompact(
    app: AppInfo,
    onClick: () -> Unit
) {
    val colors = LocalCustomColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(58.dp)
            .clickable(onClick = onClick)
    ) {
        AppIconBox(
            iconBitmap = app.iconBitmap,
            label = app.label,
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(14.dp),
            contentPadding = 6.dp,
            fallbackFontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = app.label,
            color = colors.textPrimary,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
