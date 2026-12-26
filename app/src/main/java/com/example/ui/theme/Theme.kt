package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ParshavLightColorScheme = lightColorScheme(
    primary = AshokaNavy,
    onPrimary = PureWhite,
    primaryContainer = AshokaNavySoft,
    onPrimaryContainer = AshokaNavyDeep,
    secondary = Saffron,
    onSecondary = TextPrimary,
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldGreen,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldDark,
    background = SoftCanvas,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftCanvas,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    outlineVariant = CardBorder,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed,
)

private val ParshavShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ParshavSalesTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ParshavLightColorScheme,
        typography = ParshavTypography,
        shapes = ParshavShapes,
        content = content,
    )
}
