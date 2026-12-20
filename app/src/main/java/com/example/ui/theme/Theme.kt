package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val YankiDarkColorScheme = darkColorScheme(
    primary = EchoCyan,
    onPrimary = InkDark,
    primaryContainer = EchoBlueDeep,
    onPrimaryContainer = StarWhite,
    secondary = CrystalViolet,
    onSecondary = InkDark,
    secondaryContainer = CrystalPurpleDeep,
    onSecondaryContainer = StarWhite,
    tertiary = CoinGold,
    onTertiary = InkDark,
    tertiaryContainer = CoinGoldDeep,
    onTertiaryContainer = StarWhite,
    background = NightIndigo,
    onBackground = StarWhite,
    surface = DeepNavy,
    onSurface = StarWhite,
    surfaceVariant = SurfaceTwilight,
    onSurfaceVariant = MistSilver,
    surfaceContainerLowest = NightIndigo,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = SurfaceTwilight,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = SurfaceBorder,
    outline = SurfaceBorder,
    outlineVariant = SurfaceElevated,
    error = CapeCrimson,
    onError = StarWhite
)

private val YankiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YankiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YankiDarkColorScheme,
        typography = YankiTypography,
        shapes = YankiShapes,
        content = content
    )
}
