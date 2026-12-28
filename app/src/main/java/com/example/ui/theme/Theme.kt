package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MindVerseDarkScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = DeepNavy,
    primaryContainer = Color(0xFF0E2F4A),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = SubtlePurpleSoft,
    onSecondary = Color(0xFF1E1038),
    secondaryContainer = Color(0xFF2B1E52),
    onSecondaryContainer = Color(0xFFDDD6FE),
    tertiary = CyanAccent,
    onTertiary = DeepNavy,
    tertiaryContainer = Color(0xFF0E3240),
    onTertiaryContainer = Color(0xFFA5F3FC),
    background = DeepNavy,
    onBackground = IvoryText,
    surface = DeepNavyLight,
    onSurface = IvoryText,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = IvoryMuted,
    surfaceContainerLowest = Color(0xFF070C17),
    surfaceContainerLow = DeepNavyLight,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = Color(0xFF24324F),
    outline = CharcoalBorder,
    outlineVariant = Color(0xFF1E2A42),
    error = RoseError,
    onError = Color.White,
    errorContainer = Color(0xFF4C1121),
    onErrorContainer = Color(0xFFFECDD3),
)

private val MindVerseLightScheme = lightColorScheme(
    primary = ElectricBlueDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF082F49),
    secondary = SubtlePurpleDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = Color(0xFF0891B2),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFFAFE),
    onTertiaryContainer = Color(0xFF083344),
    background = IvoryBg,
    onBackground = SlateText,
    surface = IvoryCard,
    onSurface = SlateText,
    surfaceVariant = Color(0xFFEEF2F8),
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = IvoryCard,
    surfaceContainerLow = Color(0xFFF3F5FA),
    surfaceContainer = Color(0xFFEDF0F7),
    surfaceContainerHigh = Color(0xFFE4E9F3),
    surfaceContainerHighest = Color(0xFFD9E0EE),
    outline = IvoryBorder,
    outlineVariant = Color(0xFFE8ECF4),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
)

val MindVerseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MindVerseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MindVerseDarkScheme else MindVerseLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MindVerseTypography,
        shapes = MindVerseShapes,
        content = content
    )
}
