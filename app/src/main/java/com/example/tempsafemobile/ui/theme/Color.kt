package com.example.tempsafemobile.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val DayColours = lightColorScheme(
    primary = Color(0xFF155C81),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EBF6),
    onPrimaryContainer = Color(0xFF10364B),
    secondary = Color(0xFF506575),
    background = Color(0xFFF7FAFC),
    surface = Color(0xFFF7FAFC),
    onBackground = Color(0xFF172C38),
    onSurface = Color(0xFF172C38),
    onSurfaceVariant = Color(0xFF425865)
)

internal val NightColours = darkColorScheme(
    primary = Color(0xFF95CFF4),
    onPrimary = Color(0xFF08344E),
    primaryContainer = Color(0xFF193849),
    onPrimaryContainer = Color(0xFFD4ECFA),
    secondary = Color(0xFFB4CAD8),
    background = Color(0xFF101C24),
    surface = Color(0xFF101C24),
    onBackground = Color(0xFFE0EDF4),
    onSurface = Color(0xFFE0EDF4),
    onSurfaceVariant = Color(0xFFB5C8D4)
)
