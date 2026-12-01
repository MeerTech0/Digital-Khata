package com.digital.khata.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KhataColors = lightColorScheme(
    primary = Color(0xFF1B7A3E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7E8BC),
    onPrimaryContainer = Color(0xFF00210D),
    secondary = Color(0xFFB46500),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCC0),
    onSecondaryContainer = Color(0xFF2C1600),
    background = Color(0xFFF6FBF4),
    onBackground = Color(0xFF171D18),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171D18),
    surfaceVariant = Color(0xFFE4EDE3),
    onSurfaceVariant = Color(0xFF414941),
    outline = Color(0xFF717971),
    error = Color(0xFFBA1A1A),
)

@Composable
fun KhataTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KhataColors, content = content)
}
