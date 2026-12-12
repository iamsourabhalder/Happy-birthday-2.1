package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CoralGlow,
    onPrimary = DeepPlumText,
    primaryContainer = DarkBerryContainer,
    onPrimaryContainer = CreamRoseText,
    secondary = SunGold,
    onSecondary = WarmAmberText,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = HoneyGlow,
    tertiary = SkyTeal,
    background = DarkPlumCanvas,
    onBackground = CreamRoseText,
    surface = DarkVelvetSurface,
    onSurface = CreamRoseText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SoftLavenderMuted,
    outline = SoftLavenderMuted.copy(alpha = 0.35f),
)

private val LightColorScheme = lightColorScheme(
    primary = BerryRose,
    onPrimary = OnBerryRose,
    primaryContainer = RoseBlush,
    onPrimaryContainer = DeepPlumText,
    secondary = MarigoldGold,
    onSecondary = OnMarigoldGold,
    secondaryContainer = HoneyGlow,
    onSecondaryContainer = WarmAmberText,
    tertiary = SkyTeal,
    onTertiary = OnSkyTeal,
    tertiaryContainer = MistBlue,
    onTertiaryContainer = DeepTealText,
    background = CreamCanvas,
    onBackground = PlumEspresso,
    surface = WarmIvorySurface,
    onSurface = PlumEspresso,
    surfaceVariant = PeachTintSurface,
    onSurfaceVariant = MutedCocoa,
    outline = SoftPeachOutline,
)

private val CelebrationShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
)

@Composable
fun BirthdayBoxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = CelebrationShapes,
        content = content,
    )
}
