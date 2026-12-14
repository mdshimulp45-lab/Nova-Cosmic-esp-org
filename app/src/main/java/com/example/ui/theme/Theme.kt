package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CosmicSemanticColors(
    val paidAccent: Color,
    val paidContainer: Color,
    val dueAccent: Color,
    val dueContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val brandGlow: Color,
    val borderSubtle: Color
)

private val DarkSemanticColors = CosmicSemanticColors(
    paidAccent = PaidEmerald,
    paidContainer = PaidEmeraldContainerDark,
    dueAccent = DueAmber,
    dueContainer = DueAmberContainerDark,
    heroStart = Color(0xFF150A2B),
    heroEnd = Color(0xFF28104A),
    brandGlow = NovaViolet,
    borderSubtle = CosmicOutline
)

private val LightSemanticColors = CosmicSemanticColors(
    paidAccent = PaidEmeraldDeep,
    paidContainer = PaidEmeraldContainerLight,
    dueAccent = DueAmberDeep,
    dueContainer = DueAmberContainerLight,
    heroStart = Color(0xFF180B33),
    heroEnd = Color(0xFF3A166B),
    brandGlow = NovaVioletBright,
    borderSubtle = StarlightOutline
)

val LocalCosmicColors = staticCompositionLocalOf { DarkSemanticColors }

private val DarkColorScheme = darkColorScheme(
    primary = NovaViolet,
    onPrimary = Color(0xFF110524),
    primaryContainer = NovaVioletContainerDark,
    onPrimaryContainer = NovaVioletBright,
    secondary = NebulaMagenta,
    onSecondary = Color(0xFF180529),
    secondaryContainer = NebulaMagentaContainerDark,
    onSecondaryContainer = Color(0xFFF3D6FF),
    tertiary = PaidEmerald,
    onTertiary = CosmicVoid,
    tertiaryContainer = PaidEmeraldContainerDark,
    onTertiaryContainer = PaidEmerald,
    background = CosmicVoid,
    onBackground = CosmicTextPrimary,
    surface = CosmicSurface,
    onSurface = CosmicTextPrimary,
    surfaceVariant = CosmicSurfaceElevated,
    onSurfaceVariant = CosmicTextSecondary,
    surfaceContainerLowest = CosmicVoid,
    surfaceContainerLow = CosmicSurface,
    surfaceContainer = CosmicSurfaceElevated,
    surfaceContainerHigh = CosmicSurfaceHighest,
    outline = CosmicOutline,
    outlineVariant = CosmicOutline.copy(alpha = 0.65f),
    error = AlertCoral,
    onError = CosmicVoid,
    errorContainer = AlertCoralContainerDark,
    onErrorContainer = AlertCoral
)

private val LightColorScheme = lightColorScheme(
    primary = NovaVioletDeep,
    onPrimary = Color.White,
    primaryContainer = NovaVioletContainerLight,
    onPrimaryContainer = Color(0xFF2A0852),
    secondary = NebulaMagentaDeep,
    onSecondary = Color.White,
    secondaryContainer = NebulaMagentaContainerLight,
    onSecondaryContainer = Color(0xFF3E0A69),
    tertiary = PaidEmeraldDeep,
    onTertiary = Color.White,
    tertiaryContainer = PaidEmeraldContainerLight,
    onTertiaryContainer = Color(0xFF023E2D),
    background = StarlightBackground,
    onBackground = StarlightTextPrimary,
    surface = StarlightSurface,
    onSurface = StarlightTextPrimary,
    surfaceVariant = StarlightSurfaceElevated,
    onSurfaceVariant = StarlightTextSecondary,
    surfaceContainerLowest = StarlightSurface,
    surfaceContainerLow = StarlightBackground,
    surfaceContainer = StarlightSurfaceElevated,
    surfaceContainerHigh = StarlightSurfaceHighest,
    outline = StarlightOutline,
    outlineVariant = StarlightOutline.copy(alpha = 0.7f),
    error = AlertCoralDeep,
    onError = Color.White,
    errorContainer = AlertCoralContainerLight,
    onErrorContainer = AlertCoralDeep
)

private val NovaCosmicShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NovaCosmicTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalCosmicColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NovaCosmicTypography,
            shapes = NovaCosmicShapes,
            content = content
        )
    }
}
