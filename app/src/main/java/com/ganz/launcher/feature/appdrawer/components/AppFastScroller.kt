package com.ganz.launcher.feature.appdrawer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganz.launcher.core.design.theme.CustomLauncherColors
import com.ganz.launcher.core.design.theme.LocalCustomColors
import com.ganz.launcher.core.platform.AppInfo

internal fun resolveLetterAtY(
    y: Float,
    totalHeightPx: Int,
    alphabetList: List<String>
): String? {
    if (totalHeightPx <= 0 || alphabetList.isEmpty()) return null
    val fraction = (y / totalHeightPx.toFloat()).coerceIn(0f, 0.9999f)
    val index = (fraction * alphabetList.size).toInt().coerceIn(0, alphabetList.lastIndex)
    return alphabetList[index]
}

internal fun resolveAlphabetTargetIndex(
    letter: String,
    alphabetList: List<String>,
    letterIndexMap: Map<String, Int>,
    itemCount: Int
): Int {
    if (itemCount <= 0) return -1
    if (letter == "#") return 0
    letterIndexMap[letter]?.let { return it }

    val letterPos = alphabetList.indexOf(letter)
    if (letterPos < 0) return -1

    for (i in (letterPos - 1) downTo 0) {
        letterIndexMap[alphabetList[i]]?.let { return it }
    }
    for (i in (letterPos + 1) until alphabetList.size) {
        letterIndexMap[alphabetList[i]]?.let { return it }
    }
    return -1
}

@Composable
fun AlphabetIndexBar(
    alphabetList: List<String>,
    gridState: LazyGridState,
    filteredApps: List<AppInfo>,
    colors: CustomLauncherColors = LocalCustomColors.current,
    onLetterSelected: (letter: String, isDragging: Boolean) -> Unit,
    onScrubLetterChanged: (String?) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val latestOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val latestOnScrubLetterChanged by rememberUpdatedState(onScrubLetterChanged)
    var activeScrubLetter by remember { mutableStateOf<String?>(null) }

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
            .width(32.dp)
            .fillMaxHeight()
            .padding(top = 4.dp, bottom = 8.dp, end = 2.dp)
            .pointerInput(alphabetList) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()

                    var lastLetter = resolveLetterAtY(down.position.y, size.height, alphabetList)
                    if (lastLetter != null) {
                        activeScrubLetter = lastLetter
                        latestOnScrubLetterChanged(lastLetter)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        latestOnLetterSelected(lastLetter, false)
                    }

                    val pointerId = down.id
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            change.consume()
                            val nextLetter = resolveLetterAtY(change.position.y, size.height, alphabetList)
                            if (nextLetter != null && nextLetter != lastLetter) {
                                lastLetter = nextLetter
                                activeScrubLetter = nextLetter
                                latestOnScrubLetterChanged(nextLetter)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                latestOnLetterSelected(nextLetter, true)
                            }
                        }
                    } finally {
                        activeScrubLetter = null
                        latestOnScrubLetterChanged(null)
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        alphabetList.forEach { char ->
            AlphabetLetterItem(
                char = char,
                isScrubbed = activeScrubLetter == char,
                isVisibleOnScreen = visibleInitialLetters.contains(char),
                colors = colors
            )
        }
    }
}

@Composable
fun AlphabetLetterItem(
    char: String,
    isScrubbed: Boolean = false,
    isVisibleOnScreen: Boolean,
    colors: CustomLauncherColors = LocalCustomColors.current
) {
    val backgroundColor = when {
        isScrubbed -> colors.primaryViolet
        isVisibleOnScreen -> colors.primaryViolet.copy(alpha = 0.35f)
        else -> Color.Transparent
    }
    val textColor = when {
        isScrubbed -> Color.White
        isVisibleOnScreen -> colors.primaryViolet
        else -> colors.textSecondary.copy(alpha = 0.50f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(if (isScrubbed || isVisibleOnScreen) 22.dp else 18.dp)
            .clip(CircleShape)
            .background(backgroundColor)
    ) {
        Text(
            text = char,
            color = textColor,
            fontSize = if (isScrubbed || isVisibleOnScreen) 12.sp else 10.sp,
            fontWeight = if (isScrubbed || isVisibleOnScreen) FontWeight.ExtraBold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}
