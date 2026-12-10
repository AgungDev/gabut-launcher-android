package com.ganz.launcher.feature.appdrawer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.CustomLauncherColors
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppInfo

@Composable
fun AlphabetIndexBar(
    alphabetList: List<String>,
    gridState: LazyGridState,
    filteredApps: List<AppInfo>,
    bottomPadding: Dp,
    colors: CustomLauncherColors = LocalCustomColors.current,
    onLetterSelected: (String) -> Unit
) {
    val visibleInitialLetters by remember(filteredApps) {
        derivedStateOf {
            val visibleInfos = gridState.layoutInfo.visibleItemsInfo
            if (visibleInfos.isEmpty()) return@derivedStateOf emptySet<String>()
            val set = mutableSetOf<String>()
            for (info in visibleInfos) {
                val index = info.index
                if (index in filteredApps.indices) {
                    set.add(filteredApps[index].initialLetter)
                }
            }
            set
        }
    }

    Column(
        modifier = Modifier
            .width(26.dp)
            .fillMaxHeight()
            .padding(bottom = bottomPadding + 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        alphabetList.forEach { char ->
            AlphabetLetterItem(
                char = char,
                isVisibleOnScreen = visibleInitialLetters.contains(char),
                colors = colors,
                onClick = onLetterSelected
            )
        }
    }
}

@Composable
fun AlphabetLetterItem(
    char: String,
    isVisibleOnScreen: Boolean,
    colors: CustomLauncherColors = LocalCustomColors.current,
    onClick: (String) -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(if (isVisibleOnScreen) 22.dp else 18.dp)
            .clip(CircleShape)
            .background(
                if (isVisibleOnScreen) colors.primaryViolet.copy(alpha = 0.35f)
                else Color.Transparent
            )
            .clickable { onClick(char) }
    ) {
        Text(
            text = char,
            color = if (isVisibleOnScreen) colors.primaryViolet else colors.textSecondary.copy(alpha = 0.45f),
            fontSize = if (isVisibleOnScreen) 12.sp else 10.sp,
            fontWeight = if (isVisibleOnScreen) FontWeight.ExtraBold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}
