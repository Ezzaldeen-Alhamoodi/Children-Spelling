package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.ShopCatalog

private val BrightMorningLightScheme = lightColorScheme(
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

private val BrightMorningDarkScheme = darkColorScheme(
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

private val SpringGardenLightScheme = lightColorScheme(
    primary = SpringPrimary,
    onPrimary = Color.White,
    primaryContainer = SpringPrimaryContainer,
    onPrimaryContainer = SpringOnPrimaryContainer,
    secondary = SpringSecondary,
    onSecondary = Color.White,
    secondaryContainer = SpringSecondaryContainer,
    onSecondaryContainer = SpringOnSecondaryContainer,
    tertiary = SpringTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SpringTertiaryContainer,
    onTertiaryContainer = SpringOnTertiaryContainer,
    background = SpringBackground,
    onBackground = InkOnBackground,
    surface = SpringSurface,
    onSurface = InkOnBackground,
    surfaceVariant = SpringSurfaceVariant,
    onSurfaceVariant = MutedInkVariant,
    outline = SpringOutline,
    outlineVariant = SpringOutlineVariant
)

private val SpringGardenDarkScheme = darkColorScheme(
    primary = SpringPrimaryDark,
    onPrimary = Color(0xFF003822),
    primaryContainer = SpringPrimaryContainerDark,
    onPrimaryContainer = SpringPrimaryContainer,
    secondary = SpringSecondaryDark,
    onSecondary = Color(0xFF5E002B),
    secondaryContainer = SpringSecondaryContainerDark,
    onSecondaryContainer = SpringSecondaryContainer,
    tertiary = MarigoldSecondaryDark,
    onTertiary = MarigoldOnSecondaryDark,
    tertiaryContainer = MarigoldSecondaryContainerDark,
    onTertiaryContainer = MarigoldOnSecondaryContainerDark,
    background = SpringBackgroundDark,
    onBackground = TwilightOnBackground,
    surface = SpringSurfaceDark,
    onSurface = TwilightOnBackground,
    surfaceVariant = SpringSurfaceVariantDark,
    onSurfaceVariant = TwilightOnSurfaceVariant,
    outline = TwilightOutline
)

private val CoralSeaLightScheme = lightColorScheme(
    primary = SeaPrimary,
    onPrimary = Color.White,
    primaryContainer = SeaPrimaryContainer,
    onPrimaryContainer = SeaOnPrimaryContainer,
    secondary = SeaSecondary,
    onSecondary = Color.White,
    secondaryContainer = SeaSecondaryContainer,
    onSecondaryContainer = SeaOnSecondaryContainer,
    tertiary = SeaTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SeaTertiaryContainer,
    onTertiaryContainer = SeaOnTertiaryContainer,
    background = SeaBackground,
    onBackground = InkOnBackground,
    surface = SeaSurface,
    onSurface = InkOnBackground,
    surfaceVariant = SeaSurfaceVariant,
    onSurfaceVariant = MutedInkVariant,
    outline = SeaOutline,
    outlineVariant = SeaOutlineVariant
)

private val CoralSeaDarkScheme = darkColorScheme(
    primary = SeaPrimaryDark,
    onPrimary = Color(0xFF003454),
    primaryContainer = SeaPrimaryContainerDark,
    onPrimaryContainer = SeaPrimaryContainer,
    secondary = SeaSecondaryDark,
    onSecondary = Color(0xFF5F1405),
    secondaryContainer = SeaSecondaryContainerDark,
    onSecondaryContainer = SeaSecondaryContainer,
    tertiary = TealPrimaryDark,
    onTertiary = TealOnPrimaryDark,
    tertiaryContainer = TealPrimaryContainerDark,
    onTertiaryContainer = TealOnPrimaryContainerDark,
    background = SeaBackgroundDark,
    onBackground = TwilightOnBackground,
    surface = SeaSurfaceDark,
    onSurface = TwilightOnBackground,
    surfaceVariant = SeaSurfaceVariantDark,
    onSurfaceVariant = TwilightOnSurfaceVariant,
    outline = TwilightOutline
)

private val GoldenDesertLightScheme = lightColorScheme(
    primary = DesertPrimary,
    onPrimary = Color.White,
    primaryContainer = DesertPrimaryContainer,
    onPrimaryContainer = DesertOnPrimaryContainer,
    secondary = DesertSecondary,
    onSecondary = Color.White,
    secondaryContainer = DesertSecondaryContainer,
    onSecondaryContainer = DesertOnSecondaryContainer,
    tertiary = DesertTertiary,
    onTertiary = Color.White,
    tertiaryContainer = DesertTertiaryContainer,
    onTertiaryContainer = DesertOnTertiaryContainer,
    background = DesertBackground,
    onBackground = InkOnBackground,
    surface = DesertSurface,
    onSurface = InkOnBackground,
    surfaceVariant = DesertSurfaceVariant,
    onSurfaceVariant = MutedInkVariant,
    outline = DesertOutline,
    outlineVariant = DesertOutlineVariant
)

private val GoldenDesertDarkScheme = darkColorScheme(
    primary = DesertPrimaryDark,
    onPrimary = Color(0xFF472400),
    primaryContainer = DesertPrimaryContainerDark,
    onPrimaryContainer = DesertPrimaryContainer,
    secondary = DesertSecondaryDark,
    onSecondary = TealOnPrimaryDark,
    secondaryContainer = DesertSecondaryContainerDark,
    onSecondaryContainer = DesertSecondaryContainer,
    tertiary = CoralTertiaryDark,
    onTertiary = CoralOnTertiaryDark,
    tertiaryContainer = CoralTertiaryContainerDark,
    onTertiaryContainer = CoralOnTertiaryContainerDark,
    background = DesertBackgroundDark,
    onBackground = TwilightOnBackground,
    surface = DesertSurfaceDark,
    onSurface = TwilightOnBackground,
    surfaceVariant = DesertSurfaceVariantDark,
    onSurfaceVariant = TwilightOnSurfaceVariant,
    outline = TwilightOutline
)

private val SpaceSkyLightScheme = lightColorScheme(
    primary = SpacePrimary,
    onPrimary = Color.White,
    primaryContainer = SpacePrimaryContainer,
    onPrimaryContainer = SpaceOnPrimaryContainer,
    secondary = SpaceSecondary,
    onSecondary = Color.White,
    secondaryContainer = SpaceSecondaryContainer,
    onSecondaryContainer = SpaceOnSecondaryContainer,
    tertiary = SpaceTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SpaceTertiaryContainer,
    onTertiaryContainer = SpaceOnTertiaryContainer,
    background = SpaceBackground,
    onBackground = InkOnBackground,
    surface = SpaceSurface,
    onSurface = InkOnBackground,
    surfaceVariant = SpaceSurfaceVariant,
    onSurfaceVariant = MutedInkVariant,
    outline = SpaceOutline,
    outlineVariant = SpaceOutlineVariant
)

private val SpaceSkyDarkScheme = darkColorScheme(
    primary = SpacePrimaryDark,
    onPrimary = Color(0xFF23087A),
    primaryContainer = SpacePrimaryContainerDark,
    onPrimaryContainer = SpacePrimaryContainer,
    secondary = SpaceSecondaryDark,
    onSecondary = Color(0xFF452800),
    secondaryContainer = SpaceSecondaryContainerDark,
    onSecondaryContainer = SpaceSecondaryContainer,
    tertiary = TealPrimaryDark,
    onTertiary = TealOnPrimaryDark,
    tertiaryContainer = TealPrimaryContainerDark,
    onTertiaryContainer = TealOnPrimaryContainerDark,
    background = SpaceBackgroundDark,
    onBackground = TwilightOnBackground,
    surface = SpaceSurfaceDark,
    onSurface = TwilightOnBackground,
    surfaceVariant = SpaceSurfaceVariantDark,
    onSurfaceVariant = TwilightOnSurfaceVariant,
    outline = TwilightOutline
)

fun colorSchemeForTheme(
    selectedThemeId: String,
    darkTheme: Boolean
): ColorScheme = when (selectedThemeId) {
    "theme_spring_garden" -> if (darkTheme) SpringGardenDarkScheme else SpringGardenLightScheme
    "theme_coral_sea" -> if (darkTheme) CoralSeaDarkScheme else CoralSeaLightScheme
    "theme_golden_desert" -> if (darkTheme) GoldenDesertDarkScheme else GoldenDesertLightScheme
    "theme_space_sky" -> if (darkTheme) SpaceSkyDarkScheme else SpaceSkyLightScheme
    else -> if (darkTheme) BrightMorningDarkScheme else BrightMorningLightScheme
}

fun themeHeroGradientColors(selectedThemeId: String): List<Color> = when (selectedThemeId) {
    "theme_spring_garden" -> listOf(Color(0xFF157A4F), Color(0xFF219E68), Color(0xFF116340))
    "theme_coral_sea" -> listOf(Color(0xFF026AA8), Color(0xFF0A8ED6), Color(0xFF015486))
    "theme_golden_desert" -> listOf(Color(0xFFA05900), Color(0xFFC4730A), Color(0xFF814400))
    "theme_space_sky" -> listOf(Color(0xFF4330B0), Color(0xFF6049D4), Color(0xFF2D1E85))
    else -> listOf(Color(0xFF0C8B7E), Color(0xFF14A392), Color(0xFF0A6B64))
}

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RihlatAlImlaTheme(
    selectedThemeId: String = ShopCatalog.DEFAULT_THEME_ID,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemeForTheme(
        selectedThemeId = selectedThemeId,
        darkTheme = darkTheme
    )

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
