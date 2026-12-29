package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EPramukaLightColorScheme = lightColorScheme(
    primary = MaroonPrimary,
    onPrimary = PureWhite,
    primaryContainer = MaroonSoft,
    onPrimaryContainer = MaroonDark,
    secondary = ScoutBrown,
    onSecondary = PureWhite,
    secondaryContainer = ScoutBrownSoft,
    onSecondaryContainer = ScoutBrown,
    tertiary = GoldAccent,
    onTertiary = InkDark,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = GoldDark,
    background = CreamBackground,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = CreamBorder,
    outlineVariant = ScoutBrownLight,
    error = SickRed,
    onError = PureWhite,
    errorContainer = SickRedSoft,
    onErrorContainer = MaroonDark
)

val EPramukaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EPramukaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EPramukaLightColorScheme,
        typography = Typography,
        shapes = EPramukaShapes,
        content = content
    )
}
