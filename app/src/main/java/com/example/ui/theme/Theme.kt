package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = DurumAmber,
    onSecondary = Color.White,
    secondaryContainer = SoftAmber,
    onSecondaryContainer = OnAmberContainer,
    tertiary = SageLegume,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = OnSageContainer,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentSurfaceLow,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurfaceHigh,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentSurface,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentSurfaceHigh,
    surfaceContainerHigh = ParchmentSurfaceHighest,
    surfaceContainerHighest = ParchmentSurfaceHighest,
    outline = OutlineHairline,
    outlineVariant = Color(0xFFE0DBD0),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CD5B1),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF1A4B38),
    onPrimaryContainer = Color(0xFFBFE9D1),
    secondary = Color(0xFFF3BD5F),
    onSecondary = Color(0xFF422C00),
    secondaryContainer = Color(0xFF5D4004),
    onSecondaryContainer = Color(0xFFFFDEA6),
    tertiary = Color(0xFF9ACBA9),
    onTertiary = Color(0xFF0F3822),
    tertiaryContainer = Color(0xFF234F35),
    onTertiaryContainer = Color(0xFFC7EED2),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkMuted,
    surfaceContainerLowest = Color(0xFF0A110D),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = DarkSurfaceHighest,
    surfaceContainerHighest = Color(0xFF304439),
    outline = DarkOutline,
    outlineVariant = Color(0xFF2B3A32),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CerealLegTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
