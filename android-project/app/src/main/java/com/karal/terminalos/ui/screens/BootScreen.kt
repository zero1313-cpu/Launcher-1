package com.karal.terminalos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.ui.components.BlinkingCursor
import com.karal.terminalos.ui.theme.LocalTerminalPalette
import kotlinx.coroutines.delay

@Composable
fun BootScreen(
    hostname: String,
    greeting: String,
    onComplete: () -> Unit
) {
    val palette = LocalTerminalPalette.current
    val bootLines = remember(hostname, greeting) {
        listOf(
            "KARAL TERMINAL OS  //  Android Home Shell",
            "Initializing display surface and monospace theme...",
            "Loading local DataStore preferences... OK",
            "Querying installed launchable applications... OK",
            "Binding system hardware metrics (no root)... OK",
            "Host ready: $hostname",
            greeting
        )
    }

    var visibleLines by remember { mutableIntStateOf(0) }

    LaunchedEffect(bootLines) {
        for (i in bootLines.indices) {
            delay(if (i == bootLines.lastIndex) 260L else 120L)
            visibleLines = i + 1
        }
        delay(360L)
        onComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .clickable { onComplete() }
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bootLines.take(visibleLines).forEachIndexed { index, line ->
                val isTitle = index == 0
                Text(
                    text = line,
                    color = if (isTitle) palette.primary else palette.textMuted,
                    fontFamily = palette.fontFamily,
                    fontSize = (if (isTitle) palette.baseFontSizeSp + 2f else palette.baseFontSizeSp - 1f).sp,
                    fontWeight = if (isTitle) FontWeight.Bold else FontWeight.Normal
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ">",
                    color = palette.primary,
                    fontFamily = palette.fontFamily,
                    fontSize = palette.baseFontSizeSp.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                BlinkingCursor()
            }
        }

        Text(
            text = "Tap anywhere to skip",
            color = palette.textMuted,
            fontFamily = palette.fontFamily,
            fontSize = (palette.baseFontSizeSp - 2f).sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }
}
