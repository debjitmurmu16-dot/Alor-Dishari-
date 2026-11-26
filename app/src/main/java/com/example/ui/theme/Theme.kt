package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = PureWhite,
    primaryContainer = SoftBlueTint,
    onPrimaryContainer = DeepNavy,
    secondary = GoldDeep,
    onSecondary = PureWhite,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = DeepNavy,
    tertiary = RoyalBlue,
    onTertiary = PureWhite,
    background = IvorySurface,
    onBackground = DeepNavy,
    surface = PureWhite,
    onSurface = DeepNavy,
    surfaceVariant = SoftBlueTint,
    onSurfaceVariant = RoyalBlue,
    outline = Color(0xFFBAC6DB),
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = DeepNavy,
    primaryContainer = RoyalBlue,
    onPrimaryContainer = PureWhite,
    secondary = GoldSoft,
    onSecondary = DeepNavy,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = GoldSoft,
    tertiary = BrightRoyalBlue,
    onTertiary = PureWhite,
    background = DarkBg,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC9D6EE),
    outline = Color(0xFF334B75),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

val AlorDishariShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun AlorDishariTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = AlorDishariTypography,
        shapes = AlorDishariShapes,
        content = content
    )
}
