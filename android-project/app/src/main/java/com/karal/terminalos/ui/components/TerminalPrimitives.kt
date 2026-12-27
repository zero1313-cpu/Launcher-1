package com.karal.terminalos.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.model.LauncherDestination
import com.karal.terminalos.ui.theme.LocalTerminalPalette
import kotlinx.coroutines.delay

@Composable
fun TerminalDivider(modifier: Modifier = Modifier) {
    val palette = LocalTerminalPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(palette.divider)
    )
}

@Composable
fun BlinkingCursor(modifier: Modifier = Modifier) {
    val palette = LocalTerminalPalette.current
    val alpha = if (palette.animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "cursor")
        val animated by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 520),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cursorAlpha"
        )
        animated
    } else {
        1f
    }

    Box(
        modifier = modifier
            .width(8.dp)
            .height(15.dp)
            .alpha(if (alpha > 0.4f) 1f else 0f)
            .background(palette.primary)
    )
}

@Composable
fun TypingRevealText(
    text: String,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color? = null,
    fontSizeOffsetSp: Float = 0f,
    stepDelayMs: Long = 16L
) {
    val palette = LocalTerminalPalette.current
    var visibleCount by remember(text, palette.animationsEnabled) {
        mutableIntStateOf(if (palette.animationsEnabled) 0 else text.length)
    }

    LaunchedEffect(text, palette.animationsEnabled) {
        if (!palette.animationsEnabled) {
            visibleCount = text.length
            return@LaunchedEffect
        }
        visibleCount = 0
        while (visibleCount < text.length) {
            delay(stepDelayMs)
            visibleCount += 1
        }
    }

    Text(
        text = text.take(visibleCount),
        color = color ?: palette.textMuted,
        fontFamily = palette.fontFamily,
        fontSize = (palette.baseFontSizeSp + fontSizeOffsetSp).sp,
        lineHeight = (palette.baseFontSizeSp + fontSizeOffsetSp + 5f).sp,
        modifier = modifier
    )
}

@Composable
fun TerminalSectionHeader(
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalTerminalPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                color = palette.primary,
                fontFamily = palette.fontFamily,
                fontSize = (palette.baseFontSizeSp - 1f).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            if (!trailing.isNullOrBlank()) {
                Text(
                    text = trailing,
                    color = palette.textMuted,
                    fontFamily = palette.fontFamily,
                    fontSize = (palette.baseFontSizeSp - 2f).sp
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        TerminalDivider()
    }
}

@Composable
fun TerminalKeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalTerminalPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label.padEnd(11, ' '),
            color = palette.textMuted,
            fontFamily = palette.fontFamily,
            fontSize = (palette.baseFontSizeSp - 1f).sp,
            maxLines = 1,
            modifier = Modifier.width(106.dp)
        )
        Text(
            text = ": ",
            color = palette.textMuted,
            fontFamily = palette.fontFamily,
            fontSize = (palette.baseFontSizeSp - 1f).sp
        )
        Text(
            text = value,
            color = palette.textPrimary,
            fontFamily = palette.fontFamily,
            fontSize = (palette.baseFontSizeSp - 1f).sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TerminalButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false
) {
    val palette = LocalTerminalPalette.current
    val bg = if (emphasized) palette.primary else palette.surface
    val fg = if (emphasized) {
        if (palette.isDark) androidx.compose.ui.graphics.Color.Black
        else androidx.compose.ui.graphics.Color.White
    } else {
        palette.primary
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .border(1.dp, palette.divider, RoundedCornerShape(4.dp))
            .background(bg, RoundedCornerShape(4.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontFamily = palette.fontFamily,
            fontSize = (palette.baseFontSizeSp - 1f).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TerminalNavBar(
    current: LauncherDestination,
    notificationCount: Int,
    onSelect: (LauncherDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTerminalPalette.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
    ) {
        TerminalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LauncherDestination.entries.forEach { dest ->
                val selected = dest == current
                val label = if (dest == LauncherDestination.NOTIFICATIONS && notificationCount > 0) {
                    "${dest.shortLabel} ($notificationCount)"
                } else {
                    dest.shortLabel
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = if (selected) palette.primary else palette.divider,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .background(
                            color = if (selected) palette.primaryDim else androidx.compose.ui.graphics.Color.Transparent,
                            shape = RoundedCornerShape(4.dp)
                        )
                        .clickable(role = Role.Tab) { onSelect(dest) }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) palette.primary else palette.textMuted,
                        fontFamily = palette.fontFamily,
                        fontSize = (palette.baseFontSizeSp - 2f).sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
