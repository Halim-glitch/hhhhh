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
 * JARVIS futuristic holographic color tokens.
 * Palette: deep space obsidian-navy surfaces with neon cyan, electric blue, violet, and mint accents.
 */
object JarvisColors {
    val Background = Color(0xFF070B14)
    val BackgroundSecondary = Color(0xFF0D1422)
    val CardSurface = Color(0xCC111A2E)       // Translucent dark navy glass
    val CardSurfaceSolid = Color(0xFF101829)
    val GlassSurface = Color(0x99142038)
    val GlassElevated = Color(0xE6152238)

    val Cyan = Color(0xFF00E5FF)
    val ElectricBlue = Color(0xFF2979FF)
    val Violet = Color(0xFF7865FF)
    val Mint = Color(0xFF35F2C5)
    val Amber = Color(0xFFFFB454)
    val Coral = Color(0xFFFF5C77)

    val TextPrimary = Color(0xFFF5F8FF)
    val TextSecondary = Color(0xFF91A0B7)
    val TextTertiary = Color(0xFF63738D)

    val BorderSubtle = Color(0x2891A0B7)
    val BorderGlowCyan = Color(0x5500E5FF)
    val BorderGlowViolet = Color(0x4D7865FF)
    val BorderGlowAmber = Color(0x66FFB454)
    val BorderGlowCoral = Color(0x66FF5C77)
}

private val JarvisDarkScheme = darkColorScheme(
    primary = JarvisColors.Cyan,
    onPrimary = Color(0xFF04101B),
    primaryContainer = Color(0xFF0C2A3B),
    onPrimaryContainer = Color(0xFFC4F7FF),
    secondary = JarvisColors.Violet,
    onSecondary = Color(0xFFF5F8FF),
    secondaryContainer = Color(0xFF1D1B3F),
    onSecondaryContainer = Color(0xFFDDD8FF),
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
    surfaceContainerHigh = Color(0xFF131D31),
    surfaceContainerHighest = Color(0xFF1A2640),
    outline = Color(0xFF293852),
    outlineVariant = Color(0xFF1B273D),
    error = JarvisColors.Coral,
    onError = Color(0xFF2B060D),
    errorContainer = Color(0xFF3A121C),
    onErrorContainer = Color(0xFFFFD6DD),
)

private val JarvisTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.6).sp,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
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
        fontWeight = FontWeight.Medium,
    ),
    titleSmall = TextStyle(
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.4.sp,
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
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
    ),
)

private val JarvisShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

/** Premium futuristic dark theme for the JARVIS holographic assistant interface. */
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
