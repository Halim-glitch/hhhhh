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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import app.shilex.android.assistant.Phase
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val CoreDeep = Color(0xFF050B1C)
private val CoreRingBlue = Color(0xFF0A2454)
private val IceWhite = Color(0xFFE6FBFF)

/**
 * Preserved entry point used by FloatingOrb, Onboarding, and avatar badges.
 * Standby remains static by default (zero battery cost when floating over other apps).
 */
@Composable
fun Orb(phase: Phase, modifier: Modifier = Modifier, level: Float = 0f) {
    JarvisOrb(phase = phase, modifier = modifier, level = level, animateIdle = false, showSpectrum = false)
}

/**
 * 3D Arc-Reactor holographic JARVIS AI orb matching the neon sci-fi showcase.
 *
 * Features:
 * - Radiant cyan & neon violet atmospheric glow
 * - Optional flanking horizontal neon sound-wave spectrum bars (left & right of the core)
 * - Multi-layered concentric HUD rings with segmented cyan/violet telemetry arcs and tick marks
 * - Iconic nested triangular Arc-Reactor energy core with glowing inner facets
 * - Responsive animations driven by existing [Phase] and voice [level] (0..1)
 */
@Composable
fun JarvisOrb(
    phase: Phase,
    modifier: Modifier = Modifier,
    level: Float = 0f,
    animateIdle: Boolean = true,
    showSpectrum: Boolean = false,
) {
    val energy by animateFloatAsState(
        targetValue = when (phase) {
            Phase.Off -> 0.15f
            Phase.Connecting -> 0.55f
            Phase.Listening -> 0.75f
            Phase.Speaking -> 1.0f
        },
        animationSpec = tween(500),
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
        rememberInfiniteTransition(label = "jarvisArcOrb").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(CYCLE_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "t",
        ).value
    }

    val outerTri = remember { Path() }
    val innerTri = remember { Path() }

    Canvas(modifier) {
        val c = center
        val minDim = size.minDimension
        val isTiny = minDim < 44.dp.toPx()
        val isCompact = minDim < 110.dp.toPx()
        val a = t * 2f * PI.toFloat()

        val breath = if (phase == Phase.Off && animateIdle) 0.015f * sin(a * 2f) else 0f
        val coreR = minDim * (if (isCompact) 0.42f else 0.34f) * (1f + breath + 0.06f * voice + 0.025f * energy)

        val primaryGlow = when (phase) {
            Phase.Speaking -> JarvisColors.Mint
            Phase.Connecting -> JarvisColors.PurpleBright
            else -> JarvisColors.Cyan
        }

        // 1. Wide horizontal flanking audio spectrum (only on Home centerpiece)
        if (showSpectrum && !isCompact && size.width > coreR * 2.5f) {
            drawFlankingSpectrum(
                center = c,
                coreR = coreR,
                phase = phase,
                t = t,
                voice = voice,
            )
        }

        // 2. Deep radial cyan + violet atmospheric aura
        val haloR = coreR * (if (isCompact) 1.38f else 1.62f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryGlow.copy(alpha = (0.28f + 0.20f * energy + 0.22f * voice).coerceAtMost(0.65f)),
                    JarvisColors.Violet.copy(alpha = 0.16f + 0.12f * energy),
                    Color.Transparent,
                ),
                center = c,
                radius = haloR,
            ),
            radius = haloR,
            center = c,
        )

        // 3. Expanding sound-wave ripple rings (Listening & Speaking)
        if (!isCompact && (phase == Phase.Listening || phase == Phase.Speaking)) {
            val speed = if (phase == Phase.Speaking) 3f else 2f
            for (i in 0 until 3) {
                val p = ((t * speed) + i / 3f) % 1f
                val r = coreR * (1.02f + p * (0.48f + 0.20f * voice))
                val alpha = (1f - p) * (0.38f + 0.25f * voice)
                val col = if (i % 2 == 0) primaryGlow else JarvisColors.PurpleBright
                drawCircle(
                    color = col.copy(alpha = alpha.coerceIn(0f, 0.7f)),
                    radius = r,
                    center = c,
                    style = Stroke(width = (1.6f - p * 0.7f).coerceAtLeast(0.7f) * density),
                )
            }
        }

        // 4. Deep obsidian circular base housing
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(CoreRingBlue, CoreDeep),
                center = c,
                radius = coreR,
            ),
            radius = coreR,
            center = c,
        )

        // 5. Outer luminous cyan-violet bevel ring
        val outerRingR = coreR * 0.96f
        val outerDeg = when (phase) {
            Phase.Off -> if (animateIdle) t * 360f else 0f
            Phase.Connecting -> t * 360f * 6f
            Phase.Listening -> t * 360f * 2f
            Phase.Speaking -> t * 360f * 3f
        }
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(
                    JarvisColors.Cyan,
                    JarvisColors.ElectricBlue,
                    JarvisColors.PurpleBright,
                    JarvisColors.Cyan,
                ),
                c,
            ),
            radius = outerRingR,
            center = c,
            style = Stroke(width = (if (isTiny) 1.5f else if (isCompact) 2.2f else 3.2f) * density),
        )

        // Rotating bright neon arc overlay on outer ring
        rotate(outerDeg, pivot = c) {
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, IceWhite, JarvisColors.Cyan, Color.Transparent),
                    c,
                ),
                startAngle = 0f,
                sweepAngle = if (phase == Phase.Connecting) 145f else 90f,
                useCenter = false,
                topLeft = Offset(c.x - outerRingR, c.y - outerRingR),
                size = Size(outerRingR * 2f, outerRingR * 2f),
                style = Stroke(width = (if (isTiny) 1.8f else 3.8f) * density, cap = StrokeCap.Round),
            )
            drawArc(
                color = JarvisColors.PurpleBright.copy(alpha = 0.85f),
                startAngle = 190f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(c.x - outerRingR, c.y - outerRingR),
                size = Size(outerRingR * 2f, outerRingR * 2f),
                style = Stroke(width = (if (isTiny) 1.4f else 2.6f) * density, cap = StrokeCap.Round),
            )
        }

        // 6. Mid segmented HUD ring with radial tick marks (full & compact orb)
        if (!isTiny) {
            val segR = coreR * 0.80f
            val innerDeg = when (phase) {
                Phase.Off -> if (animateIdle) -t * 360f * 0.5f else -15f
                Phase.Connecting -> -t * 360f * 8f
                Phase.Listening -> -t * 360f * 2.5f
                Phase.Speaking -> -t * 360f * 4f
            }
            // Faint track
            drawCircle(
                color = JarvisColors.Cyan.copy(alpha = 0.25f),
                radius = segR,
                center = c,
                style = Stroke(width = 1.2f * density),
            )
            // Segmented bright reactor coils
            rotate(innerDeg, pivot = c) {
                val segments = if (isCompact) 6 else 10
                val step = 360f / segments
                for (i in 0 until segments) {
                    val start = i * step + 5f
                    val sweep = step - 13f
                    val segColor = when {
                        i % 3 == 0 -> JarvisColors.PurpleBright.copy(alpha = 0.72f)
                        else -> primaryGlow.copy(alpha = 0.78f + 0.18f * energy)
                    }
                    drawArc(
                        color = segColor,
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(c.x - segR, c.y - segR),
                        size = Size(segR * 2f, segR * 2f),
                        style = Stroke(width = (if (isCompact) 2.6f else 4.2f) * density, cap = StrokeCap.Butt),
                    )
                }
            }

            // Inner glowing glass ring framing the triangle
            val innerRingR = coreR * 0.64f
            drawCircle(
                color = primaryGlow.copy(alpha = 0.55f + 0.25f * energy),
                radius = innerRingR,
                center = c,
                style = Stroke(width = (if (isCompact) 1.2f else 1.8f) * density),
            )
        }

        // 7. Iconic Arc-Reactor Triangular Core Emblem (downward-pointing inverted equilateral triangle)
        val triR = coreR * (if (isTiny) 0.58f else 0.50f) * (1f + 0.05f * voice)
        val triCenter = Offset(c.x, c.y + triR * 0.06f)

        // Core plasma glow behind triangle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    IceWhite.copy(alpha = 0.45f + 0.30f * energy + 0.20f * voice),
                    primaryGlow.copy(alpha = 0.42f + 0.20f * energy),
                    Color.Transparent,
                ),
                center = c,
                radius = triR * 1.35f,
            ),
            radius = triR * 1.35f,
            center = c,
        )

        buildInvertedTriangle(outerTri, triCenter, triR)
        buildInvertedTriangle(innerTri, triCenter, triR * 0.56f)

        // Filled translucent cyan energy core
        drawPath(
            path = outerTri,
            brush = Brush.verticalGradient(
                colors = listOf(
                    primaryGlow.copy(alpha = 0.30f + 0.22f * energy),
                    JarvisColors.ElectricBlue.copy(alpha = 0.45f),
                ),
                startY = triCenter.y - triR,
                endY = triCenter.y + triR,
            ),
        )
        // Outer luminous triangle stroke
        drawPath(
            path = outerTri,
            brush = Brush.linearGradient(
                colors = listOf(IceWhite, primaryGlow, JarvisColors.ElectricBlue),
            ),
            style = Stroke(
                width = (if (isTiny) 1.6f else if (isCompact) 2.2f else 3.2f) * density,
                join = StrokeJoin.Round,
            ),
        )

        // Inner bright faceted core triangle
        if (!isTiny) {
            drawPath(
                path = innerTri,
                color = IceWhite.copy(alpha = 0.32f + 0.30f * energy + 0.22f * voice),
            )
            drawPath(
                path = innerTri,
                color = IceWhite.copy(alpha = 0.92f),
                style = Stroke(
                    width = (if (isCompact) 1.3f else 2.0f) * density,
                    join = StrokeJoin.Round,
                ),
            )
            // Three radial facet lines connecting outer vertices to inner vertices
            for (k in 0 until 3) {
                val angle = (PI / 2.0 + k * 2.0 * PI / 3.0).toFloat()
                val pOut = Offset(triCenter.x + triR * cos(angle), triCenter.y + triR * sin(angle))
                val pIn = Offset(triCenter.x + triR * 0.56f * cos(angle), triCenter.y + triR * 0.56f * sin(angle))
                drawLine(
                    color = primaryGlow.copy(alpha = 0.72f),
                    start = pOut,
                    end = pIn,
                    strokeWidth = (if (isCompact) 1f else 1.5f) * density,
                )
            }
        }
    }
}

private fun buildInvertedTriangle(path: Path, center: Offset, radius: Float) {
    path.reset()
    // Vertices at 90° (bottom tip), 210° (top-left), 330° (top-right)
    for (k in 0 until 3) {
        val angle = (PI / 2.0 + k * 2.0 * PI / 3.0).toFloat()
        val x = center.x + radius * cos(angle)
        val y = center.y + radius * sin(angle)
        if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}

private fun DrawScope.drawFlankingSpectrum(
    center: Offset,
    coreR: Float,
    phase: Phase,
    t: Float,
    voice: Float,
) {
    val startGap = coreR * 1.18f
    val maxReach = (size.width / 2f) - 4.dp.toPx()
    if (maxReach <= startGap) return

    // Horizontal luminous horizon line
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                JarvisColors.PurpleBright.copy(alpha = 0.65f),
                JarvisColors.Cyan.copy(alpha = 0.75f),
                Color.Transparent,
            ),
            startX = 0f,
            endX = center.x - startGap * 0.9f,
        ),
        start = Offset(0f, center.y),
        end = Offset(center.x - startGap * 0.9f, center.y),
        strokeWidth = 1.2f * density,
    )
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                JarvisColors.Cyan.copy(alpha = 0.75f),
                JarvisColors.PurpleBright.copy(alpha = 0.65f),
                Color.Transparent,
            ),
            startX = center.x + startGap * 0.9f,
            endX = size.width,
        ),
        start = Offset(center.x + startGap * 0.9f, center.y),
        end = Offset(size.width, center.y),
        strokeWidth = 1.2f * density,
    )

    // Symmetrical vertical spectrum bars on left & right wings
    val barsPerSide = 12
    val span = maxReach - startGap
    val step = span / barsPerSide
    val maxBarH = coreR * 0.42f
    val barW = 2.dp.toPx()

    for (i in 0 until barsPerSide) {
        val norm = i / barsPerSide.toFloat()
        val env = sin((1f - norm) * PI.toFloat()).coerceAtLeast(0.15f)
        val wave = when (phase) {
            Phase.Off -> 0.25f + 0.35f * abs(sin(i * 0.85f + t * 2f * PI.toFloat()))
            Phase.Connecting -> 0.3f + 0.65f * abs(sin(i * 0.6f - t * 6f * PI.toFloat()))
            Phase.Listening -> (0.28f + 0.70f * voice) * (0.45f + 0.55f * abs(sin(i * 0.75f + t * 4f * PI.toFloat())))
            Phase.Speaking -> (0.48f + 0.50f * voice) * (0.45f + 0.55f * abs(sin(i * 0.9f - t * 6f * PI.toFloat())))
        }
        val h = (maxBarH * env * wave).coerceAtLeast(3.dp.toPx())
        val col = if (norm < 0.45f) JarvisColors.Cyan else JarvisColors.PurpleBright
        val alpha = (1f - norm * 0.65f) * 0.85f

        val rightX = center.x + startGap + i * step
        val leftX = center.x - startGap - i * step
        drawLine(
            color = col.copy(alpha = alpha),
            start = Offset(rightX, center.y - h / 2f),
            end = Offset(rightX, center.y + h / 2f),
            strokeWidth = barW,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = col.copy(alpha = alpha),
            start = Offset(leftX, center.y - h / 2f),
            end = Offset(leftX, center.y + h / 2f),
            strokeWidth = barW,
            cap = StrokeCap.Round,
        )
    }
}

private const val CYCLE_MS = 9_000
