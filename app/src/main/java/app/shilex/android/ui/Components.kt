package app.shilex.android.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.shilex.android.Branding
import app.shilex.android.assistant.Phase
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Deep obsidian sci-fi backdrop with subtle cyan & neon violet atmospheric glows.
 */
@Composable
fun JarvisBackdrop(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        JarvisColors.Background,
                        Color(0xFF070C1B),
                        JarvisColors.Background,
                    ),
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            // Subtle upper-center cyan aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(JarvisColors.Cyan.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.28f),
                    radius = size.minDimension * 0.78f,
                ),
                radius = size.minDimension * 0.78f,
                center = Offset(size.width * 0.5f, size.height * 0.28f),
            )
            // Soft violet ambient corner glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(JarvisColors.Violet.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.65f),
                    radius = size.minDimension * 0.65f,
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.85f, size.height * 0.65f),
            )
            // Faint left electric-blue aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(JarvisColors.ElectricBlue.copy(alpha = 0.07f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.42f),
                    radius = size.minDimension * 0.55f,
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.12f, size.height * 0.42f),
            )
        }
        content()
    }
}

/**
 * Metallic glowing JARVIS wordmark matching the showcase header typography.
 */
@Composable
fun JarvisLogoText(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 21.sp,
) {
    Text(
        text = Branding.ASSISTANT_NAME,
        style = TextStyle(
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 4.5.sp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE0F7FF),
                    JarvisColors.Cyan,
                    Color(0xFFB4A7FF),
                ),
            ),
        ),
        modifier = modifier,
    )
}

/**
 * Glowing circular/rounded icon medallion used in Settings, Automations, Activity, and Quick Actions.
 */
@Composable
fun GlowingIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    circular: Boolean = true,
) {
    val shape = if (circular) CircleShape else RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(tint.copy(alpha = 0.28f), tint.copy(alpha = 0.10f)),
                ),
            )
            .border(1.dp, tint.copy(alpha = 0.48f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/**
 * Translucent dark-navy glass card with neon cyan-to-violet border and optional directional accent glow wash.
 */
@Composable
fun HolographicCard(
    modifier: Modifier = Modifier,
    accentColor: Color = JarvisColors.Cyan,
    secondaryColor: Color = JarvisColors.Violet,
    leftGlowColor: Color? = null,
    borderAlpha: Float = 0.36f,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = if (leftGlowColor != null) {
        Brush.horizontalGradient(
            colors = listOf(
                leftGlowColor.copy(alpha = 0.22f),
                JarvisColors.CardSurface.copy(alpha = 0.90f),
                secondaryColor.copy(alpha = 0.12f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                JarvisColors.CardSurface.copy(alpha = 0.90f),
                JarvisColors.BackgroundSecondary.copy(alpha = 0.86f),
            ),
        )
    }
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        (leftGlowColor ?: accentColor).copy(alpha = borderAlpha),
                        secondaryColor.copy(alpha = borderAlpha * 0.78f),
                        accentColor.copy(alpha = borderAlpha * 0.45f),
                    ),
                ),
                shape = shape,
            )
            .padding(contentPadding),
        content = content,
    )
}

/**
 * Lighter glassmorphic panel for quick-action tiles, inline strips, and chips.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    accentColor: Color = JarvisColors.Cyan,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.CenterStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.14f),
                        JarvisColors.CardSurfaceSolid.copy(alpha = 0.86f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.50f),
                        JarvisColors.Violet.copy(alpha = 0.24f),
                    ),
                ),
                shape = shape,
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * Primary futuristic CTA button with luminous cyan-to-electric-blue gradient fill.
 */
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentStart: Color = JarvisColors.Cyan,
    accentEnd: Color = JarvisColors.ElectricBlue,
) {
    val shape = RoundedCornerShape(15.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = JarvisColors.CardSurfaceSolid,
            contentColor = Color(0xFF03101A),
            disabledContentColor = JarvisColors.TextTertiary,
        ),
        modifier = modifier.heightIn(min = 52.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(shape)
                .background(
                    if (enabled) {
                        Brush.horizontalGradient(listOf(accentStart, accentEnd))
                    } else {
                        SolidColor(JarvisColors.CardSurfaceSolid)
                    },
                )
                .border(
                    width = 1.dp,
                    color = if (enabled) JarvisColors.Cyan.copy(alpha = 0.72f) else JarvisColors.BorderSubtle,
                    shape = shape,
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

/** Secondary outlined button with subtle glowing border. */
@Composable
fun NeonOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = JarvisColors.Cyan,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (enabled) 0.52f else 0.18f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = accentColor.copy(alpha = 0.10f),
            contentColor = accentColor,
            disabledContentColor = JarvisColors.TextTertiary,
        ),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Futuristic uppercase section header with a glowing vertical gradient bar.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color = JarvisColors.Cyan,
    icon: ImageVector? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            GlowingIconBadge(icon = icon, tint = accentColor, size = 28.dp, iconSize = 15.dp)
            Spacer(Modifier.width(9.dp))
        } else {
            Box(
                Modifier
                    .width(3.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(accentColor, JarvisColors.Violet))),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            color = accentColor.copy(alpha = 0.95f),
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/**
 * Live status pill with an optional animated pulsing glow dot.
 */
@Composable
fun StatusIndicator(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    pulsing: Boolean = false,
    dot: Boolean = true,
) {
    val pulseAlpha = if (pulsing) {
        rememberInfiniteTransition(label = "statusPulse").animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
            label = "pulse",
        ).value
    } else {
        1f
    }
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(JarvisColors.CardSurfaceSolid.copy(alpha = 0.88f))
            .border(1.dp, color.copy(alpha = 0.42f), RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (dot) {
            Box(Modifier.size(8.dp), contentAlignment = Alignment.Center) {
                if (pulsing) {
                    Box(Modifier.size(8.dp).background(color.copy(alpha = pulseAlpha * 0.45f), CircleShape))
                }
                Box(Modifier.size(5.5.dp).background(color.copy(alpha = pulseAlpha), CircleShape))
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
        )
    }
}

/**
 * Lightweight audio-reactive waveform driven by existing voice [level] (0..1) and [phase].
 */
@Composable
fun VoiceWaveform(
    phase: Phase,
    level: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 21,
) {
    val smoothLevel by animateFloatAsState(
        targetValue = level.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "waveLevel",
    )
    val active = phase != Phase.Off
    val t = if (!active) {
        0f
    } else {
        rememberInfiniteTransition(label = "waveform").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
            label = "waveT",
        ).value
    }

    Canvas(modifier.height(26.dp)) {
        val spacing = 4.5.dp.toPx()
        val totalSpacing = spacing * (barCount - 1)
        val barWidth = ((size.width - totalSpacing) / barCount).coerceIn(2.2.dp.toPx(), 4.dp.toPx())
        val contentWidth = barCount * barWidth + totalSpacing
        val startX = (size.width - contentWidth) / 2f
        val mid = (barCount - 1) / 2f

        for (i in 0 until barCount) {
            val distFromCenter = abs(i - mid) / mid.coerceAtLeast(1f)
            val envelope = (1f - distFromCenter * 0.72f).coerceAtLeast(0.16f)
            val amp = when (phase) {
                Phase.Off -> (0.14f + 0.16f * sin(i * 0.9f).let(::abs)) * envelope
                Phase.Connecting -> {
                    val wave = 0.5f + 0.5f * sin((t * 2f * PI.toFloat()) - i * 0.45f)
                    (0.18f + 0.58f * wave) * envelope
                }
                Phase.Listening -> {
                    val harmonic = 0.5f + 0.5f * sin((t * 4f * PI.toFloat()) + i * 0.7f)
                    (0.18f + (0.30f + 0.65f * smoothLevel) * harmonic) * envelope
                }
                Phase.Speaking -> {
                    val harmonic = 0.5f + 0.5f * sin((t * 6f * PI.toFloat()) - i * 0.62f)
                    (0.25f + (0.50f + 0.35f * smoothLevel) * harmonic) * envelope
                }
            }.coerceIn(0.10f, 1f)

            val barHeight = size.height * amp
            val x = startX + i * (barWidth + spacing)
            val y = (size.height - barHeight) / 2f
            val color = when {
                !active -> if (distFromCenter < 0.45f) JarvisColors.Cyan.copy(alpha = 0.36f) else JarvisColors.Violet.copy(alpha = 0.32f)
                phase == Phase.Connecting -> if (i % 2 == 0) JarvisColors.PurpleBright else JarvisColors.Cyan
                phase == Phase.Speaking -> if (distFromCenter < 0.4f) JarvisColors.Mint else JarvisColors.Cyan
                else -> if (distFromCenter < 0.42f) JarvisColors.Cyan else JarvisColors.PurpleBright
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

/**
 * Vibrant neon purple-violet user chat bubble matching the showcase Chat view.
 */
@Composable
fun UserMessageBubble(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
        Column(
            Modifier
                .widthIn(max = 286.dp)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF6D28D9),
                            Color(0xFF8B5CF6),
                        ),
                    ),
                )
                .border(1.dp, Color(0x99C4B5FD), shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                text = "You",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE9D8FD),
                modifier = Modifier.padding(bottom = 2.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
        }
    }
}

/**
 * Dark-glass assistant chat bubble with mini glowing Arc-Reactor JARVIS avatar matching the showcase.
 */
@Composable
fun AssistantMessageBubble(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .padding(top = 2.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(JarvisColors.Background)
                .border(1.dp, JarvisColors.Cyan.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            JarvisOrb(Phase.Off, Modifier.size(26.dp), animateIdle = false)
        }
        val shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
        Column(
            Modifier
                .widthIn(max = 286.dp)
                .clip(shape)
                .background(JarvisColors.CardSurface.copy(alpha = 0.94f))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(JarvisColors.Cyan.copy(alpha = 0.42f), JarvisColors.Violet.copy(alpha = 0.32f)),
                    ),
                    shape = shape,
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                text = Branding.ASSISTANT_NAME,
                style = MaterialTheme.typography.labelSmall,
                color = JarvisColors.Cyan,
                modifier = Modifier.padding(bottom = 3.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisColors.TextPrimary,
            )
        }
    }
}

/**
 * Distinctive holographic card for permissions and system access disclosures.
 */
@Composable
fun PermissionCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    badge: String = "Permission required",
    accentColor: Color = JarvisColors.Cyan,
    icon: ImageVector = ShieldIcon,
    footer: @Composable ColumnScope.() -> Unit,
) {
    HolographicCard(
        modifier = modifier,
        accentColor = accentColor,
        leftGlowColor = accentColor,
        borderAlpha = 0.52f,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            GlowingIconBadge(icon = icon, tint = accentColor, size = 38.dp, iconSize = 19.dp)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                Text(badge.uppercase(), style = MaterialTheme.typography.labelSmall, color = accentColor)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = JarvisColors.TextSecondary)
        Spacer(Modifier.height(12.dp))
        footer()
    }
}

/**
 * Distinctive safety & alert card for microphone-off, sensitive-action warnings, and confirmation prompts.
 */
@Composable
fun ActionConfirmationCard(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    badge: String = "Safety check",
    accentColor: Color = JarvisColors.Amber,
    icon: ImageVector = ShieldIcon,
    actions: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        accentColor.copy(alpha = 0.18f),
                        JarvisColors.CardSurfaceSolid.copy(alpha = 0.94f),
                    ),
                ),
            )
            .border(1.2.dp, accentColor.copy(alpha = 0.60f), shape)
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlowingIconBadge(icon = icon, tint = accentColor, size = 38.dp, iconSize = 19.dp)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                Text(badge.uppercase(), style = MaterialTheme.typography.labelSmall, color = accentColor)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = JarvisColors.TextSecondary)
        Spacer(Modifier.height(12.dp))
        actions()
    }
}

/** Premium setting row helper (also backs InfoRow). */
@Composable
fun PremiumSettingRow(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
            if (detail.isNotEmpty()) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/** Subtle divider for separating rows inside HolographicCard sections. */
@Composable
fun GlassDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = JarvisColors.BorderSubtle.copy(alpha = 0.45f),
    )
}

// --- Preserved public composables used across all existing screens ---

/** A titled group of rows on a translucent holographic glass card. */
@Composable
fun Section(title: String?, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            SectionHeader(title)
        }
        HolographicCard(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            content = content,
        )
    }
}

/** A titled section card with a glowing left icon badge and subtle colored wash (for Settings & Automations). */
@Composable
fun IconSection(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    HolographicCard(
        modifier = modifier,
        accentColor = accentColor,
        leftGlowColor = accentColor,
        borderAlpha = 0.40f,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlowingIconBadge(icon = icon, tint = accentColor, size = 38.dp, iconSize = 19.dp)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = JarvisColors.TextPrimary)
                if (!subtitle.isNullOrEmpty()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }
        GlassDivider()
        content()
    }
}

/** One setting: a title, a plain-language explanation and a switch. */
@Composable
fun SwitchRow(title: String, detail: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) JarvisColors.TextPrimary else JarvisColors.TextTertiary,
            )
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) Muted else JarvisColors.TextTertiary,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = JarvisColors.Violet,
                checkedBorderColor = JarvisColors.Cyan.copy(alpha = 0.6f),
                uncheckedThumbColor = JarvisColors.TextSecondary,
                uncheckedTrackColor = JarvisColors.BackgroundSecondary,
                uncheckedBorderColor = JarvisColors.BorderSubtle,
            ),
        )
    }
}

/** A row of text with an optional trailing control. */
@Composable
fun InfoRow(title: String, detail: String, trailing: @Composable (() -> Unit)? = null) {
    PremiumSettingRow(title = title, detail = detail, trailing = trailing)
}

/** A small rounded label, e.g. "Standby" or "On phone". */
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier, dot: Boolean = true) {
    StatusIndicator(text = text, color = color, modifier = modifier, pulsing = false, dot = dot)
}

// --- Custom Vector Icons (zero extra dependencies) ---

val MicIcon: ImageVector by lazy {
    ImageVector.Builder("Mic", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 14f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            lineTo(15f, 5f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 3.34f, 9f, 5f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            close()
            moveTo(17.3f, 11f)
            curveToRelative(0f, 3f, -2.54f, 5.1f, -5.3f, 5.1f)
            reflectiveCurveTo(6.7f, 14f, 6.7f, 11f)
            lineTo(5f, 11f)
            curveToRelative(0f, 3.41f, 2.72f, 6.23f, 6f, 6.72f)
            lineTo(11f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3.28f)
            curveToRelative(3.28f, -0.48f, 6f, -3.3f, 6f, -6.72f)
            horizontalLineToRelative(-1.7f)
            close()
        }
    }.build()
}

val ShieldIcon: ImageVector by lazy {
    ImageVector.Builder("Shield", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            lineTo(4f, 5.5f)
            verticalLineTo(11f)
            curveToRelative(0f, 5.15f, 3.41f, 9.88f, 8f, 11f)
            curveToRelative(4.59f, -1.12f, 8f, -5.85f, 8f, -11f)
            verticalLineTo(5.5f)
            lineTo(12f, 2f)
            close()
            moveTo(11f, 15f)
            lineTo(7.5f, 11.5f)
            lineTo(8.91f, 10.09f)
            lineTo(11f, 12.17f)
            lineTo(15.59f, 7.59f)
            lineTo(17f, 9f)
            lineTo(11f, 15f)
            close()
        }
    }.build()
}

val MicOffIcon: ImageVector by lazy {
    ImageVector.Builder("MicOff", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 11f)
            horizontalLineToRelative(-1.7f)
            curveToRelative(0f, 0.74f, -0.16f, 1.43f, -0.43f, 2.05f)
            lineToRelative(1.23f, 1.23f)
            curveToRelative(0.56f, -0.98f, 0.9f, -2.09f, 0.9f, -3.28f)
            close()
            moveTo(14.98f, 11.17f)
            curveToRelative(0f, -0.06f, 0.02f, -0.11f, 0.02f, -0.17f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 3.34f, 9f, 5f)
            verticalLineToRelative(0.18f)
            lineToRelative(5.98f, 5.99f)
            close()
            moveTo(4.27f, 3f)
            lineTo(3f, 4.27f)
            lineToRelative(6.01f, 6.01f)
            verticalLineTo(11f)
            curveToRelative(0f, 1.66f, 1.33f, 3f, 2.99f, 3f)
            curveToRelative(0.22f, 0f, 0.44f, -0.03f, 0.65f, -0.08f)
            lineToRelative(1.66f, 1.66f)
            curveToRelative(-0.71f, 0.33f, -1.5f, 0.52f, -2.31f, 0.52f)
            curveToRelative(-2.76f, 0f, -5.3f, -2.1f, -5.3f, -5.1f)
            horizontalLineTo(5f)
            curveToRelative(0f, 3.41f, 2.72f, 6.23f, 6f, 6.72f)
            verticalLineTo(21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3.28f)
            curveToRelative(0.91f, -0.13f, 1.77f, -0.45f, 2.54f, -0.9f)
            lineTo(19.73f, 21f)
            lineTo(21f, 19.73f)
            lineTo(4.27f, 3f)
            close()
        }
    }.build()
}

val BoltIcon: ImageVector by lazy {
    ImageVector.Builder("Bolt", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(13f, 2f)
            lineTo(4f, 14f)
            horizontalLineToRelative(7f)
            lineToRelative(-1f, 8f)
            lineToRelative(9f, -12f)
            horizontalLineToRelative(-7f)
            lineToRelative(1f, -8f)
            close()
        }
    }.build()
}

val SparkleIcon: ImageVector by lazy {
    ImageVector.Builder("Sparkle", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            lineTo(14.4f, 9.6f)
            lineTo(22f, 12f)
            lineTo(14.4f, 14.4f)
            lineTo(12f, 22f)
            lineTo(9.6f, 14.4f)
            lineTo(2f, 12f)
            lineTo(9.6f, 9.6f)
            close()
        }
    }.build()
}

val SunIcon: ImageVector by lazy {
    ImageVector.Builder("Sun", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 7f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
            reflectiveCurveToRelative(5f, -2.24f, 5f, -5f)
            reflectiveCurveToRelative(-2.24f, -5f, -5f, -5f)
            close()
            moveTo(11f, 1f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11f, 20f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(1f, 11f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(2f)
            horizontalLineTo(1f)
            close()
            moveTo(20f, 11f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.build()
}

val GlobeIcon: ImageVector by lazy {
    ImageVector.Builder("Globe", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(11f, 19.93f)
            curveTo(7.05f, 19.44f, 4f, 16.08f, 4f, 12f)
            curveToRelative(0f, -0.62f, 0.08f, -1.21f, 0.21f, -1.79f)
            lineTo(9f, 15f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            verticalLineToRelative(1.93f)
            close()
            moveTo(17.9f, 17.39f)
            curveToRelative(-0.26f, -0.81f, -1f, -1.39f, -1.9f, -1.39f)
            horizontalLineToRelative(-1f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineTo(8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineTo(7f)
            horizontalLineToRelative(2f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-0.41f)
            curveTo(17.93f, 5.77f, 20f, 8.65f, 20f, 12f)
            curveToRelative(0f, 2.08f, -0.8f, 3.97f, -2.1f, 5.39f)
            close()
        }
    }.build()
}

val ClockIcon: ImageVector by lazy {
    ImageVector.Builder("Clock", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.41f, 0f, -8f, -3.59f, -8f, -8f)
            reflectiveCurveToRelative(3.59f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.59f, 8f, 8f)
            reflectiveCurveToRelative(-3.59f, 8f, -8f, 8f)
            close()
            moveTo(12.5f, 7f)
            horizontalLineTo(11f)
            verticalLineToRelative(6f)
            lineToRelative(5.25f, 3.15f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4.5f, -2.67f)
            close()
        }
    }.build()
}

val BatteryIcon: ImageVector by lazy {
    ImageVector.Builder("Battery", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.67f, 4f)
            horizontalLineTo(14f)
            verticalLineTo(2f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineTo(8.33f)
            curveTo(7.6f, 4f, 7f, 4.6f, 7f, 5.33f)
            verticalLineToRelative(15.33f)
            curveTo(7f, 21.4f, 7.6f, 22f, 8.33f, 22f)
            horizontalLineToRelative(7.33f)
            curveTo(16.4f, 22f, 17f, 21.4f, 17f, 20.67f)
            verticalLineTo(5.33f)
            curveTo(17f, 4.6f, 16.4f, 4f, 15.67f, 4f)
            close()
        }
    }.build()
}

val PauseIcon: ImageVector by lazy {
    ImageVector.Builder("Pause", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 19f)
            horizontalLineToRelative(4f)
            verticalLineTo(5f)
            horizontalLineTo(6f)
            verticalLineToRelative(14f)
            close()
            moveTo(14f, 5f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(4f)
            verticalLineTo(5f)
            horizontalLineToRelative(-4f)
            close()
        }
    }.build()
}

val BellIcon: ImageVector by lazy {
    ImageVector.Builder("Bell", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            close()
            moveTo(18f, 16f)
            verticalLineToRelative(-5f)
            curveToRelative(0f, -3.07f, -1.63f, -5.64f, -4.5f, -6.32f)
            verticalLineTo(4f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
            verticalLineToRelative(0.68f)
            curveTo(7.64f, 5.36f, 6f, 7.92f, 6f, 11f)
            verticalLineToRelative(5f)
            lineToRelative(-2f, 2f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-1f)
            lineToRelative(-2f, -2f)
            close()
        }
    }.build()
}

val SlidersIcon: ImageVector by lazy {
    ImageVector.Builder("Sliders", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 17f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-2f)
            horizontalLineTo(3f)
            close()
            moveTo(3f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            verticalLineTo(5f)
            horizontalLineTo(3f)
            close()
            moveTo(13f, 21f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            close()
            moveTo(7f, 9f)
            verticalLineToRelative(2f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineTo(9f)
            horizontalLineTo(7f)
            close()
            moveTo(21f, 13f)
            verticalLineToRelative(-2f)
            horizontalLineTo(11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            close()
            moveTo(15f, 9f)
            horizontalLineToRelative(2f)
            verticalLineTo(7f)
            horizontalLineToRelative(4f)
            verticalLineTo(5f)
            horizontalLineToRelative(-4f)
            verticalLineTo(3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(6f)
            close()
        }
    }.build()
}
