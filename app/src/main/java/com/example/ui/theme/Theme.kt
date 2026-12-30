package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = TealOnPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = TealOnPrimaryContainer,
    secondary = MarigoldSecondary,
    onSecondary = MarigoldOnSecondary,
    secondaryContainer = MarigoldSecondaryContainer,
    onSecondaryContainer = MarigoldOnSecondaryContainer,
    tertiary = CoralTertiary,
    onTertiary = CoralOnTertiary,
    tertiaryContainer = CoralTertiaryContainer,
    onTertiaryContainer = CoralOnTertiaryContainer,
    background = CreamBackground,
    onBackground = InkOnBackground,
    surface = CreamSurface,
    onSurface = InkOnBackground,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = MutedInkVariant,
    outline = SoftOutline,
    outlineVariant = SoftOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealPrimaryContainerDark,
    onPrimaryContainer = TealOnPrimaryContainerDark,
    secondary = MarigoldSecondaryDark,
    onSecondary = MarigoldOnSecondaryDark,
    secondaryContainer = MarigoldSecondaryContainerDark,
    onSecondaryContainer = MarigoldOnSecondaryContainerDark,
    tertiary = CoralTertiaryDark,
    onTertiary = CoralOnTertiaryDark,
    tertiaryContainer = CoralTertiaryContainerDark,
    onTertiaryContainer = CoralOnTertiaryContainerDark,
    background = TwilightBackground,
    onBackground = TwilightOnBackground,
    surface = TwilightSurface,
    onSurface = TwilightOnBackground,
    surfaceVariant = TwilightSurfaceVariant,
    onSurfaceVariant = TwilightOnSurfaceVariant,
    outline = TwilightOutline
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RihlatAlImlaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Enforce RTL layout direction across the entire Arabic application
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
