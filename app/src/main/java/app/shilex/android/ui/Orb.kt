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
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import app.shilex.android.assistant.Phase
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CoreObsidian = Color(0xFF060E20)
private val CoreMidnight = Color(0xFF0D2047)

/**
 * Preserved entry point used by HomeScreen, Onboarding, and FloatingOrb.
 * Delegates to [JarvisOrb] so every surface receives the 3D holographic redesign.
 * Standby remains static by default (zero battery cost over other apps when used in FloatingOrb).
 */
@Composable
fun Orb(phase: Phase, modifier: Modifier = Modifier, level: Float = 0f) {
    JarvisOrb(phase = phase, modifier = modifier, level = level, animateIdle = false)
}

/**
 * 3D futuristic holographic JARVIS AI orb.
 *
 * Visual states driven by existing [Phase] and voice [level] (0..1):
 * - Off (Idle/Standby): Poised obsidian-cyan holographic sphere with crisp precision HUD ring.
 * - Connecting (Thinking): Fast dual counter-rotating telemetry arcs in cyan & violet.
 * - Listening: Expanding glowing sound-wave ripple rings and voice-reactive plasma core.
 * - Speaking: High-energy mint-cyan volumetric waves and radiant outer harmonics.
 */
@Composable
fun JarvisOrb(
    phase: Phase,
    modifier: Modifier = Modifier,
    level: Float = 0f,
    animateIdle: Boolean = true,
) {
    val energy by animateFloatAsState(
        targetValue = when (phase) {
            Phase.Off -> 0.08f
            Phase.Connecting -> 0.45f
            Phase.Listening -> 0.65f
            Phase.Speaking -> 1.0f
        },
        animationSpec = tween(550),
        label = "orbEnergy",
    )
    val voice by animateFloatAsState(
        targetValue = level.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "orbVoice",
    )

    val shouldAnimate = phase != Phase.Off || animateIdle
    val t = if (!shouldAnimate) {
        0f
    } else {
        rememberInfiniteTransition(label = "jarvisOrb").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(CYCLE_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "t",
        ).value
    }

    val lights = remember {
        listOf(
            JarvisColors.Cyan,
            JarvisColors.ElectricBlue,
            JarvisColors.Violet,
            JarvisColors.Mint,
        )
    }
    val spherePath = remember { Path() }

    Canvas(modifier) {
        val c = center
        val minDim = size.minDimension
        val isCompact = minDim < 110.dp.toPx()
        val a = t * 2f * PI.toFloat()

        // Gentle idle breathing when animateIdle is enabled on Home
        val breath = if (phase == Phase.Off && animateIdle) 0.018f * sin(a * 2f) else 0f
        val coreRadius = minDim * (if (isCompact) 0.34f else 0.29f) * (1f + breath + 0.08f * voice + 0.03f * energy)
        val wobble = when (phase) {
            Phase.Off -> 0.006f
            Phase.Connecting -> 0.022f
            Phase.Listening -> 0.028f + 0.09f * voice
            Phase.Speaking -> 0.048f + 0.08f * voice
        }

        // 1. Deep atmospheric holographic glow halo
        val haloColor = when (phase) {
            Phase.Speaking -> JarvisColors.Mint
            Phase.Connecting -> JarvisColors.Violet
            else -> JarvisColors.Cyan
        }
        val haloRadius = coreRadius * (if (isCompact) 1.5f else 1.72f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    haloColor.copy(alpha = (0.16f + 0.20f * energy + 0.22f * voice).coerceAtMost(0.56f)),
                    JarvisColors.Violet.copy(alpha = 0.09f + 0.08f * energy),
                    Color.Transparent,
                ),
                center = c,
                radius = haloRadius,
            ),
            radius = haloRadius,
            center = c,
        )

        // 2. Animated glowing sound-wave ripple rings (Listening & Speaking)
        if (!isCompact && (phase == Phase.Listening || phase == Phase.Speaking)) {
            val rippleCount = 3
            val speed = if (phase == Phase.Speaking) 3f else 2f
            for (rIndex in 0 until rippleCount) {
                val progress = ((t * speed) + rIndex / rippleCount.toFloat()) % 1f
                val rippleR = coreRadius * (1.06f + progress * (0.58f + 0.25f * voice))
                val rippleAlpha = (1f - progress) * (0.34f + 0.26f * voice)
                val ringColor = if (phase == Phase.Speaking && rIndex % 2 == 0) JarvisColors.Mint else JarvisColors.Cyan
                drawCircle(
                    color = ringColor.copy(alpha = rippleAlpha.coerceIn(0f, 0.65f)),
                    radius = rippleR,
                    center = c,
                    style = Stroke(width = (1.6f - progress * 0.8f).coerceAtLeast(0.7f) * density),
                )
            }
        }

        // 3. Outer precision HUD orbital ring (segmented telemetry arcs)
        val outerRingR = coreRadius * (if (isCompact) 1.26f else 1.30f)
        val ringStroke = (if (isCompact) 1.6f else 1.8f) * density
        // Subtle base orbital track
        drawCircle(
            color = JarvisColors.Cyan.copy(alpha = 0.16f + 0.12f * energy),
            radius = outerRingR,
            center = c,
            style = Stroke(width = 1f * density),
        )
        // Rotating cyan HUD arcs
        val outerDeg = when (phase) {
            Phase.Off -> if (animateIdle) t * 360f else 18f
            Phase.Connecting -> t * 360f * 6f
            Phase.Listening -> t * 360f * 2f
            Phase.Speaking -> t * 360f * 3f
        }
        rotate(outerDeg, pivot = c) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, JarvisColors.Cyan.copy(alpha = 0.85f), JarvisColors.Mint, Color.Transparent),
                    c,
                ),
                startAngle = 0f,
                sweepAngle = if (phase == Phase.Connecting) 130f else 95f,
                useCenter = false,
                topLeft = Offset(c.x - outerRingR, c.y - outerRingR),
                size = Size(outerRingR * 2f, outerRingR * 2f),
                style = Stroke(width = ringStroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = JarvisColors.Violet.copy(alpha = 0.65f),
                startAngle = 195f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(c.x - outerRingR, c.y - outerRingR),
                size = Size(outerRingR * 2f, outerRingR * 2f),
                style = Stroke(width = ringStroke * 0.85f, cap = StrokeCap.Round),
            )
        }

        // Counter-rotating inner telemetry ring (full-size orb only)
        if (!isCompact) {
            val midRingR = coreRadius * 1.15f
            val innerDeg = when (phase) {
                Phase.Off -> if (animateIdle) -t * 360f * 0.5f else -24f
                Phase.Connecting -> -t * 360f * 8f
                Phase.Listening -> -t * 360f * 3f
                Phase.Speaking -> -t * 360f * 4f
            }
            rotate(innerDeg, pivot = c) {
                val arcCount = 4
                for (i in 0 until arcCount) {
                    drawArc(
                        color = if (i % 2 == 0) JarvisColors.Cyan.copy(alpha = 0.42f + 0.35f * energy) else JarvisColors.Violet.copy(alpha = 0.45f),
                        startAngle = i * 90f + 12f,
                        sweepAngle = 44f,
                        useCenter = false,
                        topLeft = Offset(c.x - midRingR, c.y - midRingR),
                        size = Size(midRingR * 2f, midRingR * 2f),
                        style = Stroke(width = 1.2f * density, cap = StrokeCap.Round),
                    )
                }
            }
        }

        // 4. Organic 3D glassmorphic plasma sphere silhouette
        spherePath.reset()
        for (i in 0..POINTS) {
            val th = i * 2f * PI.toFloat() / POINTS
            val wave = 0.50f * sin(3f * th + 3f * a) +
                0.32f * sin(5f * th - 2f * a) +
                0.18f * sin(2f * th + 5f * a)
            val r = coreRadius * (1f + wobble * wave)
            val x = c.x + r * cos(th)
            val y = c.y + r * sin(th)
            if (i == 0) spherePath.moveTo(x, y) else spherePath.lineTo(x, y)
        }
        spherePath.close()

        clipPath(spherePath) {
            // Deep 3D obsidian-midnight spherical volume
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CoreMidnight, CoreObsidian),
                    center = Offset(c.x - coreRadius * 0.18f, c.y - coreRadius * 0.18f),
                    radius = coreRadius * 1.15f,
                ),
                radius = coreRadius * 1.25f,
                center = c,
            )

            // Drifting holographic plasma lights inside the glass sphere
            lights.forEachIndexed { i, color ->
                val dir = if (i % 2 == 0) 1f else -1f
                val angle = a * (i + 1) * dir + i * 1.65f
                val orbitR = coreRadius * (0.34f + 0.14f * energy)
                val spot = Offset(c.x + orbitR * cos(angle), c.y + orbitR * sin(angle))
                val spotAlpha = when {
                    phase == Phase.Off -> if (i == 0) 0.58f else 0.34f
                    phase == Phase.Speaking && i == 3 -> 0.85f
                    else -> 0.72f
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = spotAlpha), Color.Transparent),
                        center = spot,
                        radius = coreRadius * 0.92f,
                    ),
                    radius = coreRadius * 1.25f,
                    center = c,
                )
            }

            // Subtle 3D holographic meridian rings for sci-fi depth (non-compact only)
            if (!isCompact) {
                val meridianColor = JarvisColors.Cyan.copy(alpha = 0.20f + 0.16f * energy)
                val ellW = coreRadius * 1.62f
                val ellH = coreRadius * (0.58f + 0.14f * sin(a * 2f))
                rotate(22f + sin(a) * 10f, pivot = c) {
                    drawOval(
                        color = meridianColor,
                        topLeft = Offset(c.x - ellW / 2f, c.y - ellH / 2f),
                        size = Size(ellW, ellH),
                        style = Stroke(width = 1f * density),
                    )
                }
                rotate(-34f - cos(a) * 10f, pivot = c) {
                    drawOval(
                        color = JarvisColors.Violet.copy(alpha = 0.22f + 0.14f * energy),
                        topLeft = Offset(c.x - ellW / 2f, c.y - ellH * 0.75f / 2f),
                        size = Size(ellW, ellH * 0.75f),
                        style = Stroke(width = 1f * density),
                    )
                }
            }

            // Inner reactor energy core pulse
            val reactorR = coreRadius * (0.28f + 0.12f * voice + 0.06f * energy)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f + 0.25f * energy),
                        JarvisColors.Cyan.copy(alpha = 0.45f),
                        Color.Transparent,
                    ),
                    center = c,
                    radius = reactorR * 1.8f,
                ),
                radius = reactorR * 1.8f,
                center = c,
            )

            // 3D Glassmorphism specular highlight (upper-left refraction)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.36f),
                        Color.White.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(c.x - coreRadius * 0.34f, c.y - coreRadius * 0.38f),
                    radius = coreRadius * 0.72f,
                ),
                radius = coreRadius * 1.2f,
                center = c,
            )
        }

        // 5. Crisp Fresnel rim edge around the 3D holographic sphere
        drawPath(
            path = spherePath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.55f),
                    JarvisColors.Cyan.copy(alpha = 0.72f),
                    JarvisColors.Violet.copy(alpha = 0.52f),
                ),
                start = Offset(c.x - coreRadius, c.y - coreRadius),
                end = Offset(c.x + coreRadius, c.y + coreRadius),
            ),
            style = Stroke(width = (if (isCompact) 1.4f else 1.8f) * density),
        )
    }
}

private const val CYCLE_MS = 10_000
private const val POINTS = 84
