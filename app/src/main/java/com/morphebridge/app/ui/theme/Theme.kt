package com.morphebridge.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MorpheDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF3B5C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF4A1422),
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = Color(0xFF7DD3FC),
    onSecondary = Color(0xFF062536),
    secondaryContainer = Color(0xFF153243),
    onSecondaryContainer = Color(0xFFCAE9FA),
    tertiary = Color(0xFF34D399),
    background = Color(0xFF0B0E14),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF121722),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF1A2232),
    onSurfaceVariant = Color(0xFF9BA8BD),
    outline = Color(0xFF2B364B),
    error = Color(0xFFF87171),
    onError = Color(0xFF3B0A0A)
)

@Composable
fun MorpheBridgeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MorpheDarkColorScheme,
        content = content
    )
}
