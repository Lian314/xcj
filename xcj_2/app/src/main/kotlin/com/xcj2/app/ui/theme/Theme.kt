package com.xcj2.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val StarIndigoDark = Color(0xFF141118)
val StarIndigoSurface = Color(0xFF231B16)
val StarIndigoCard = Color(0xFF33261B)
val AmberGold = Color(0xFFF6D36B)
val NeonTeal = Color(0xFF35C4B6)
val RiftPurple = Color(0xFF9C72E8)
val CrimsonFox = Color(0xFFD6453A)
val TextPrimary = Color(0xFFF7EEDB)
val TextSecondary = Color(0xFFD1C3A5)

private val Xcj2DarkScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = Color(0xFF1F140A),
    secondary = NeonTeal,
    onSecondary = Color(0xFF0A1D1B),
    tertiary = RiftPurple,
    background = StarIndigoDark,
    surface = StarIndigoSurface,
    surfaceVariant = StarIndigoCard,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    error = CrimsonFox
)

@Composable
fun Xcj2Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Xcj2DarkScheme,
        content = content
    )
}
