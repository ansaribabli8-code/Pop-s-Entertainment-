package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PopsDarkColorScheme = darkColorScheme(
    primary = BrushedGold,
    onPrimary = VoidObsidian,
    primaryContainer = GoldWash,
    onPrimaryContainer = ChampagneGold,
    secondary = AntiqueAmber,
    onSecondary = VoidObsidian,
    secondaryContainer = ElevatedCard,
    onSecondaryContainer = WarmParchment,
    tertiary = DemoCrimson,
    onTertiary = AlabasterIvory,
    background = VoidObsidian,
    onBackground = AlabasterIvory,
    surface = VelvetCharcoal,
    onSurface = AlabasterIvory,
    surfaceVariant = SmokedSlate,
    onSurfaceVariant = MutedPewter,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = VelvetCharcoal,
    surfaceContainer = SmokedSlate,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = SurfaceHighest,
    outline = HairlineGoldSlate,
    outlineVariant = HairlineGoldSlate.copy(alpha = 0.6f),
    error = SoftError,
    onError = VoidObsidian
)

val PopsShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PopsEntertainmentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PopsDarkColorScheme,
        typography = PopsTypography,
        shapes = PopsShapes,
        content = content
    )
}
