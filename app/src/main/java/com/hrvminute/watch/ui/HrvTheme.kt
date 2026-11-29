package com.hrvminute.watch.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

private val HrvColors = Colors(
    primary = Color(0xFF7FE3C0),
    primaryVariant = Color(0xFF3FC9A3),
    secondary = Color(0xFF9AA7B4),
    secondaryVariant = Color(0xFF6D7A87),
    background = Color(0xFF080B0F),
    surface = Color(0xFF141A21),
    error = Color(0xFFFF8A80),
    onPrimary = Color(0xFF05241C),
    onSecondary = Color(0xFF0A0F14),
    onBackground = Color(0xFFE8EEF4),
    onSurface = Color(0xFFE8EEF4),
    onError = Color(0xFF2A0505),
)

@Composable
fun HrvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colors = HrvColors, content = content)
}
