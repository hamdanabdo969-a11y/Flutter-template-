package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = FlutterSky400,
    onPrimary = StudioNavy950,
    primaryContainer = Color(0xFF0C3554),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = DartBlue300,
    onSecondary = StudioNavy950,
    secondaryContainer = Color(0xFF172D5A),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = BuildEmerald400,
    onTertiary = StudioNavy950,
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = StudioNavy950,
    onBackground = Color(0xFFF1F5F9),
    surface = StudioNavy900,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = StudioNavy800,
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = StudioNavy950,
    surfaceContainerLow = StudioNavy900,
    surfaceContainer = StudioNavy800,
    surfaceContainerHigh = StudioNavy700,
    surfaceContainerHighest = StudioNavy600,
    outline = StudioSlateBorder,
    outlineVariant = Color(0xFF1E2E4A),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519)
)

private val StudioLightColorScheme = lightColorScheme(
    primary = FlutterSky600,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = DartBlue500,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = BuildEmerald500,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF065F46),
    background = StudioPaper50,
    onBackground = StudioInk900,
    surface = StudioSurfaceWhite,
    onSurface = StudioInk900,
    surfaceVariant = StudioPaper100,
    onSurfaceVariant = StudioInk600,
    surfaceContainerLowest = StudioSurfaceWhite,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = StudioPaper50,
    surfaceContainerHigh = StudioPaper100,
    surfaceContainerHighest = Color(0xFFDFE8F2),
    outline = StudioBorderLight,
    outlineVariant = Color(0xFFE2E8F0),
    error = BuildRose500,
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FlutterKitStudioTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

/**
 * Generates a cohesive preview ColorScheme from any user-selected brand seed color
 * so the Live Interactive Template Preview immediately reflects the user's chosen palette.
 */
fun buildPreviewColorScheme(seedColor: Color, darkTheme: Boolean): ColorScheme {
    return if (darkTheme) {
        darkColorScheme(
            primary = seedColor,
            onPrimary = Color(0xFF04101C),
            primaryContainer = seedColor.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFFF8FAFC),
            secondary = seedColor.copy(alpha = 0.85f),
            onSecondary = Color(0xFF04101C),
            background = Color(0xFF0B1120),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0xFF111827),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF1E293B),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF334155),
            error = Color(0xFFFB7185)
        )
    } else {
        lightColorScheme(
            primary = seedColor,
            onPrimary = Color.White,
            primaryContainer = seedColor.copy(alpha = 0.14f),
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = seedColor.copy(alpha = 0.80f),
            onSecondary = Color.White,
            background = Color(0xFFF8FAFC),
            onBackground = Color(0xFF0F172A),
            surface = Color.White,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFFCBD5E1),
            error = Color(0xFFE11D48)
        )
    }
}
