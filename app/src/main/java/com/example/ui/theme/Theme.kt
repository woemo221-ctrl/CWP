package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CwpColorScheme = darkColorScheme(
    primary = GoldAntique,
    onPrimary = NavyAbyss,
    primaryContainer = NavyElevated,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = NavyAbyss,
    secondaryContainer = NavyCard,
    onSecondaryContainer = WhiteSoft,
    tertiary = EmeraldWin,
    onTertiary = NavyAbyss,
    background = NavyDeep,
    onBackground = WhiteSoft,
    surface = NavySurface,
    onSurface = WhiteSoft,
    surfaceVariant = NavyCard,
    onSurfaceVariant = SlateLight,
    outline = NavyBorder,
    outlineVariant = GoldMuted,
    error = CoralAlert,
    onError = NavyAbyss,
)

private val CwpShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(26.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun CwpTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CwpColorScheme,
        typography = CwpTypography,
        shapes = CwpShapes,
        content = content,
    )
}
