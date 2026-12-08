package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OverPulseColorScheme = lightColorScheme(
    primary = NeonLime,
    onPrimary = MidnightSlate,
    primaryContainer = NeonLimeDark,
    onPrimaryContainer = NeonLime,
    secondary = ElectricCyan,
    onSecondary = MidnightSlate,
    secondaryContainer = ElectricCyanDark,
    onSecondaryContainer = ElectricCyan,
    tertiary = AmberGold,
    onTertiary = MidnightSlate,
    tertiaryContainer = AmberGoldDark,
    onTertiaryContainer = AmberGold,
    error = RoseDanger,
    onError = TextPrimary,
    errorContainer = RoseDangerDark,
    onErrorContainer = RoseDanger,
    background = MidnightSlate,
    onBackground = TextPrimary,
    surface = CardSlate,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondary,
    outline = BorderSlate,
    outlineVariant = BorderBright
)

val OverPulseShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun OverPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OverPulseColorScheme,
        typography = OverPulseTypography,
        shapes = OverPulseShapes,
        content = content
    )
}
