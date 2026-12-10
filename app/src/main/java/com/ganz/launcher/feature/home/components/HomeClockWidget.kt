package com.ganz.launcher.feature.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.LocalCustomColors

@Composable
fun HomeClockWidget(
    hourString: String,
    minuteString: String,
    dateString: String
) {
    val colors = LocalCustomColors.current
    Column {
        val clockAnnotated = buildAnnotatedString {
            withStyle(style = SpanStyle(color = colors.textPrimary)) {
                append(hourString)
            }
            withStyle(style = SpanStyle(color = colors.primaryViolet)) {
                append(":$minuteString")
            }
        }
        Text(
            text = clockAnnotated,
            fontSize = 48.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = (-1).sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = dateString,
            color = colors.textPrimary.copy(alpha = 0.9f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
