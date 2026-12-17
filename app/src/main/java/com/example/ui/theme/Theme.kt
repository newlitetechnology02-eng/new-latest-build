package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GreenMobColorScheme = darkColorScheme(
    primary = NeonEmerald,
    onPrimary = ObsidianBlack,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = ElectricMint,
    secondary = CyberTeal,
    onSecondary = ObsidianBlack,
    secondaryContainer = CyberTealContainer,
    onSecondaryContainer = CrispMintWhite,
    tertiary = CoinGold,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = CrispMintWhite,
    surface = CarbonSurface,
    onSurface = CrispMintWhite,
    surfaceVariant = EmeraldSurfaceContainer,
    onSurfaceVariant = MutedSage,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = EmeraldSurfaceLow,
    surfaceContainer = EmeraldSurfaceContainer,
    surfaceContainerHigh = EmeraldSurfaceHigh,
    outline = EmeraldBorder,
    outlineVariant = SubtlePine,
    error = AlertRed,
    onError = CrispMintWhite,
    errorContainer = AlertRedContainer,
    onErrorContainer = CrispMintWhite
)

val GreenMobShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GreenMobTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GreenMobColorScheme,
        typography = GreenMobTypography,
        shapes = GreenMobShapes,
        content = content
    )
}
