package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = MintLight,
    onPrimary = DeepForestOnPrimary,
    primaryContainer = ForestContainerDark,
    onPrimaryContainer = PaleMintText,
    secondary = SoftSageDark,
    onSecondary = OnSageDark,
    secondaryContainer = EucalyptusContainerDark,
    onSecondaryContainer = EucalyptusTextDark,
    tertiary = OliveLightDark,
    onTertiary = OnOliveDark,
    tertiaryContainer = OliveContainerDark,
    onTertiaryContainer = OliveTextDark,
    background = NightPineBg,
    onBackground = SoftWhitePine,
    surface = NightSurface,
    onSurface = SoftWhitePine,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = MutedMintText,
    surfaceContainerLowest = SurfaceLowestDark,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainer = SurfaceMidDark,
    surfaceContainerHigh = SurfaceHighDark,
    surfaceContainerHighest = SurfaceHighestDark,
    outline = OutlineSageDark,
    outlineVariant = OutlineSubtleDark,
    error = CalmErrorDark
)

private val LightColorScheme = lightColorScheme(
    primary = ForestSage,
    onPrimary = PureWhite,
    primaryContainer = SoftMintMist,
    onPrimaryContainer = DeepPineText,
    secondary = MutedEucalyptus,
    onSecondary = PureWhite,
    secondaryContainer = WhisperSage,
    onSecondaryContainer = DarkMossText,
    tertiary = OliveLeaf,
    onTertiary = PureWhite,
    tertiaryContainer = SoftOliveMist,
    onTertiaryContainer = DeepOliveText,
    background = AlabasterWhite,
    onBackground = CharcoalPine,
    surface = PureWhite,
    onSurface = CharcoalPine,
    surfaceVariant = DewMint,
    onSurfaceVariant = SageSlate,
    surfaceContainerLowest = SurfaceLowestLight,
    surfaceContainerLow = SurfaceLowLight,
    surfaceContainer = SurfaceMidLight,
    surfaceContainerHigh = SurfaceHighLight,
    surfaceContainerHighest = SurfaceHighestLight,
    outline = OutlineSageLight,
    outlineVariant = OutlineSubtleLight,
    error = CalmErrorLight
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun DailyAdhkarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
