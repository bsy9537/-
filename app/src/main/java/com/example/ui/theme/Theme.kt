package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TripMateLightColorScheme = lightColorScheme(
    primary = MintPrimary,
    onPrimary = PureWhite,
    primaryContainer = MintLight,
    onPrimaryContainer = MintDark,
    secondary = InkDark,
    onSecondary = PureWhite,
    secondaryContainer = MintSoft,
    onSecondaryContainer = MintDark,
    tertiary = CatFood,
    onTertiary = PureWhite,
    background = SlateBackground,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftGraySurface,
    onSurfaceVariant = InkSecondary,
    outline = SubtleDivider,
    outlineVariant = HairlineDivider,
    error = BudgetOverRed,
    onError = PureWhite,
    errorContainer = BudgetOverBg,
    onErrorContainer = BudgetOverRed,
)

private val TripMateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun TripMateTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TripMateLightColorScheme,
        typography = Typography,
        shapes = TripMateShapes,
        content = content,
    )
}
