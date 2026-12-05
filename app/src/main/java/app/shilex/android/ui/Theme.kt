package app.shilex.android.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * JARVIS neon holographic color tokens matching the dark 3D sci-fi showcase.
 */
object JarvisColors {
    val Background = Color(0xFF040711)
    val BackgroundSecondary = Color(0xFF0A1022)
    val CardSurface = Color(0xD80D1529)       // Deep translucent navy glass
    val CardSurfaceSolid = Color(0xFF0E162B)
    val GlassSurface = Color(0xAA121C36)
    val GlassElevated = Color(0xE6141F3A)

    val Cyan = Color(0xFF00E5FF)
    val ElectricBlue = Color(0xFF2979FF)
    val Violet = Color(0xFF8B5CF6)
    val PurpleBright = Color(0xFFA855F7)
    val PurpleDeep = Color(0xFF5B21B6)
    val Mint = Color(0xFF22E5A8)
    val Amber = Color(0xFFFFA834)
    val Coral = Color(0xFFFF5C77)

    val TextPrimary = Color(0xFFF5F8FF)
    val TextSecondary = Color(0xFF94A3B8)
    val TextTertiary = Color(0xFF64748B)

    val BorderSubtle = Color(0x2E94A3B8)
    val BorderGlowCyan = Color(0x6600E5FF)
    val BorderGlowViolet = Color(0x668B5CF6)
    val BorderGlowAmber = Color(0x66FFA834)
    val BorderGlowCoral = Color(0x66FF5C77)
}

private val JarvisDarkScheme = darkColorScheme(
    primary = JarvisColors.Cyan,
    onPrimary = Color(0xFF03101A),
    primaryContainer = Color(0xFF0C2A3B),
    onPrimaryContainer = Color(0xFFC4F7FF),
    secondary = JarvisColors.Violet,
    onSecondary = Color(0xFFF5F8FF),
    secondaryContainer = Color(0xFF23194D),
    onSecondaryContainer = Color(0xFFE9D8FD),
    tertiary = JarvisColors.Amber,
    onTertiary = Color(0xFF211400),
    tertiaryContainer = Color(0xFF33230C),
    onTertiaryContainer = Color(0xFFFFE0B2),
    background = JarvisColors.Background,
    onBackground = JarvisColors.TextPrimary,
    surface = JarvisColors.Background,
    onSurface = JarvisColors.TextPrimary,
    surfaceVariant = JarvisColors.CardSurfaceSolid,
    onSurfaceVariant = JarvisColors.TextSecondary,
    surfaceContainer = JarvisColors.BackgroundSecondary,
    surfaceContainerHigh = Color(0xFF121C33),
    surfaceContainerHighest = Color(0xFF1A2542),
    outline = Color(0xFF293856),
    outlineVariant = Color(0xFF1A253D),
    error = JarvisColors.Coral,
    onError = Color(0xFF2B060D),
    errorContainer = Color(0xFF3A121C),
    onErrorContainer = Color(0xFFFFD6DD),
)

private val JarvisTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp,
    ),
    titleMedium = TextStyle(
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = TextStyle(
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.3.sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodySmall = TextStyle(
        fontSize = 12.5.sp,
        lineHeight = 17.5.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
    ),
    labelMedium = TextStyle(
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
    ),
)

private val JarvisShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

/** Premium futuristic dark neon theme for JARVIS. */
@Composable
fun ShilexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JarvisDarkScheme,
        typography = JarvisTypography,
        shapes = JarvisShapes,
        content = content,
    )
}

// Preserved short names used across existing screens.
val Accent: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
val Background: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background
val Surface: Color @Composable @ReadOnlyComposable get() = JarvisColors.CardSurface
val Muted: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant
val Warning: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.tertiary
val Highlight: Color @Composable @ReadOnlyComposable get() = JarvisColors.Mint
val SecondaryAccent: Color @Composable @ReadOnlyComposable get() = JarvisColors.Violet
