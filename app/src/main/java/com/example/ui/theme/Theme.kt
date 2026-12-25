package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CandyDarkColorScheme = darkColorScheme(
    primary = BerryPrimary,
    onPrimary = Color.White,
    primaryContainer = BerryPrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = MintSecondary,
    onSecondary = Color(0xFF002922),
    secondaryContainer = Color(0xFF0A4D45),
    onSecondaryContainer = Color(0xFFA7FFF0),
    tertiary = SugarGold,
    onTertiary = Color(0xFF3A2300),
    tertiaryContainer = Color(0xFF5A3900),
    onTertiaryContainer = SugarGoldLight,
    background = NightBg,
    onBackground = NightOnBg,
    surface = NightSurface,
    onSurface = NightOnBg,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    error = DangerCoral,
    onError = Color.White,
)

private val CandyLightColorScheme = lightColorScheme(
    primary = BerryPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD8EB),
    onPrimaryContainer = Color(0xFF5B002D),
    secondary = MintSecondary,
    onSecondary = Color(0xFF002922),
    secondaryContainer = Color(0xFFC2FFF5),
    onSecondaryContainer = Color(0xFF00473B),
    tertiary = SugarGold,
    onTertiary = Color(0xFF3A2300),
    tertiaryContainer = SugarGoldLight,
    onTertiaryContainer = Color(0xFF4D2E00),
    background = SkyLightBg,
    onBackground = SkyOnBg,
    surface = SkySurface,
    onSurface = SkyOnBg,
    surfaceVariant = SkySurfaceVariant,
    onSurfaceVariant = SkyOnSurfaceVariant,
    error = DangerCoral,
    onError = Color.White,
)

val CandyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp),
)

@Composable
fun CandyBoomTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) CandyDarkColorScheme else CandyLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = CandyShapes,
        content = content,
    )
}
